// Groovy imports for schema management tasks
import groovy.json.JsonSlurper
import groovy.json.JsonOutput
import java.security.MessageDigest
import java.util.regex.Pattern

// Task для скачивания GraphQL схемы из Stratz API
tasks.register('downloadSchema') {
    group = 'codegen'
    description = 'Downloads the latest GraphQL schema from Stratz API via introspection'
    
    // Resolve files and properties at configuration time (not execution time)
    def schemaFile = file("${project.projectDir}/src/main/resources/graphql/schema.graphqls")
    def introspectionFile = file("${project.projectDir}/src/main/resources/introspection-query.graphql")
    def token = project.findProperty('stratzApiToken') ?: System.getenv('STRATZ_API_TOKEN')
    
    doLast {
        if (!token) {
            throw new GradleException(
                """
                |Stratz API token not found. Please provide it via:
                |  1. gradle.properties: stratzApiToken=YOUR_TOKEN
                |  2. Environment variable: STRATZ_API_TOKEN=YOUR_TOKEN
                |  3. Command line: ./gradlew downloadSchema -PstratzApiToken=YOUR_TOKEN
                """.stripMargin()
            )
        }
        
        println "Downloading GraphQL schema from Stratz API..."
        
        // Read introspection query
        def introspectionQuery = introspectionFile.text
        
        // Execute introspection query
        def url = new URL('https://api.stratz.com/graphql')
        def connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = 'POST'
        connection.doOutput = true
        connection.setRequestProperty('Content-Type', 'application/json')
        connection.setRequestProperty('User-Agent', 'STRATZ_API')
        connection.setRequestProperty('Authorization', "Bearer ${token}")
        
        def requestBody = JsonOutput.toJson([query: introspectionQuery])
        connection.outputStream.withWriter('UTF-8') { it.write(requestBody) }
        
        if (connection.responseCode != 200) {
            def errorMessage = connection.errorStream?.text ?: 'Unknown error'
            throw new GradleException("Failed to download schema (HTTP ${connection.responseCode}): ${errorMessage}")
        }
        
        def response = new JsonSlurper().parse(connection.inputStream)
        
        if (response.errors) {
            throw new GradleException("GraphQL errors: ${JsonOutput.prettyPrint(JsonOutput.toJson(response.errors))}")
        }
        
        // Convert introspection result to SDL format
        def sdl = IntrospectionToSDL.convert(response)
        
        // Save schema
        schemaFile.text = sdl
        
        println "✓ Schema downloaded successfully (${schemaFile.length() / 1024} KB)"
        println "  Location: ${schemaFile.absolutePath}"
    }
}

// Task для проверки изменений схемы и автоматического обновления версии
tasks.register('updateSchemaAndVersion') {
    group = 'codegen'
    description = 'Downloads schema, checks for changes, and updates version if needed'
    
    // Resolve file at configuration time (not execution time)
    def schemaFile = file("${project.projectDir}/src/main/resources/graphql/schema.graphqls")
    
    doLast {
        
        // Calculate hash of current schema before download
        def oldHash = null
        if (schemaFile.exists()) {
            def md = MessageDigest.getInstance('SHA-256')
            md.update(schemaFile.bytes)
            oldHash = md.digest().encodeHex().toString()
        }
        
        // Download new schema
        println "Checking for schema updates from Stratz API..."
        tasks.downloadSchema.actions.each { it.execute(tasks.downloadSchema) }
        
        // Calculate hash of new schema
        def md = MessageDigest.getInstance('SHA-256')
        md.update(schemaFile.bytes)
        def newHash = md.digest().encodeHex().toString()
        
        if (oldHash == newHash) {
            println "✓ Schema is up to date (hash: ${newHash.take(8)}...)"
            println "  No version bump needed"
            return
        }
        
        println "✗ Schema has changed!"
        println "  Old hash: ${oldHash?.take(8) ?: 'none'}..."
        println "  New hash: ${newHash.take(8)}..."
        println ""
        
        // Read current version
        def currentVersion = project.version.toString()
        def versionParts = currentVersion.replace('-SNAPSHOT', '').split('\\.')
        
        if (versionParts.length != 3) {
            throw new GradleException("Invalid version format: ${currentVersion}. Expected: major.minor.patch")
        }
        
        // Increment minor version
        def major = versionParts[0].toInteger()
        def minor = versionParts[1].toInteger()
        def newVersion = "${major}.${minor + 1}.0-SNAPSHOT"
        
        // Update version in root build.gradle
        def buildGradle = file("${rootProject.projectDir}/build.gradle")
        def buildGradleContent = buildGradle.text
        def updatedContent = buildGradleContent.replaceAll(
            /(version\s*=\s*['"])${Pattern.quote(currentVersion)}(['"])/,
            "\$1${newVersion}\$2"
        )
        buildGradle.text = updatedContent
        
        println "✓ Version updated: ${currentVersion} → ${newVersion}"
        println ""
        println "Next steps:"
        println "  1. Review changes: git diff ${schemaFile.name}"
        println "  2. Build & publish: ./gradlew clean build publishToMavenLocal"
        println "  3. Commit: git add . && git commit -m 'Update schema to v${newVersion}'"
    }
}
