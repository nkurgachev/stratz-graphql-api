# Stratz GraphQL API

Java-библиотека для Stratz GraphQL API: сгенерированные типы и клиент для выполнения запросов.

## Modules

- `codegen`: DGS codegen и сгенерированные GraphQL-типы
- `client`: базовый HTTP/GraphQL клиент и Spring Boot autoconfiguration

## Usage

```gradle
dependencies {
    implementation 'io.github.nkurgachev:stratz-graphql-api-codegen:1.0.1'
    implementation 'io.github.nkurgachev:stratz-graphql-api-client:1.0.1'
}
```

Пакеты:
- generated: `io.github.nkurgachev.stratz.generated`
- client: `io.github.nkurgachev.stratz.client`

## Local Configuration

Для скачивания схемы нужен токен Stratz:

```properties
stratzApiToken=YOUR_TOKEN
```

Можно также передать через `STRATZ_API_TOKEN`.

## Development

```bash
./gradlew clean build
./gradlew publishToMavenLocal
```

Полезные задачи:

```bash
./gradlew :codegen:downloadSchema
./gradlew :codegen:updateSchemaAndVersion
./gradlew :codegen:generateJava
```

## Maven Central Release

Ручной релиз:

```bash
./gradlew clean publish
```

Авто-релиз настроен в `.github/workflows/release-maven-central.yml`.

Требуемые GitHub Secrets:
- `CENTRAL_TOKEN_USERNAME`
- `CENTRAL_TOKEN_PASSWORD`
- `GPG_PRIVATE_KEY`
- `GPG_PASSPHRASE`

## Security

Никогда не коммитьте секреты в `gradle.properties`. При утечке обязательно отзывайте токены/ключи и выпускайте новые.

## License

MIT
