# Stratz GraphQL API Client Library

**Java библиотека для работы с Stratz GraphQL API** - автоматическая кодогенерация типобезопасных клиентов для получения статистики Dota 2.

> 🎯 **Назначение**: Предоставляет готовые Java-типы и клиент для взаимодействия со Stratz API без ручного написания моделей данных.

## 🚀 Возможности

- ✅ **Автоматическая кодогенерация** - 513 типов Java из GraphQL схемы
- ✅ **Type-safe queries** - строгая типизация запросов и ответов
- ✅ **Автообновление схемы** - Gradle tasks для синхронизации с Stratz API
- ✅ **Версионирование** - автоматический bump версии при изменении схемы
- ✅ **Maven Local публикация** - готово для использования в других проектах

## 📦 Структура проекта

```
stratz-graphql-api/
├── codegen/                    # Netflix DGS кодогенерация
│   ├── build.gradle           # DGS plugin 8.3.0
│   └── src/main/resources/
│       └── graphql/
│           └── schema.graphqls  # GraphQL схема Stratz API (196 KB)
├── gradle/
│   └── schemaTasks.groovy     # Задачи для управления схемой
└── build.gradle               # Корневая конфигурация
```

## 🛠️ Использование

### Подключение в проект

**build.gradle:**
```gradle
dependencies {
    implementation 'com.batrobot:stratz-graphql-api-codegen:1.0.0'
}

repositories {
    mavenLocal()  // Убедитесь, что Maven Local подключен
}
```

**Пример использования сгенерированных типов:**
```java
@Service
@RequiredArgsConstructor
public class MyService {
**Пример использования сгенерированных типов:**
```java
import com.batrobot.stratz.generated.*;

// Используйте любые из 513 автоматически сгенерированных типов
// Примеры: DotaQuery, MatchType, PlayerType, LeagueType, HeroType и т.д.

// Все типы находятся в пакете: com.batrobot.stratz.generated
```

> 💡 **Подсказка**: Эта библиотека предоставляет только типы данных. Для выполнения запросов используйте любой GraphQL клиент (например, [graphql-java](https://www.graphql-java.com/) или [Spring for GraphQL](https://spring.io/projects/spring-graphql)). Автоматически (рекомендуется)

**1. Скачать актуальную схему + обновить версию:**
```bash
./gradlew :codegen:updateSchemaAndVersion
```

Эта команда:
- ✅ Скачивает свежую схему из Stratz API
- ✅ Сравнивает с текущей версией (по SHA-256 hash)
- ✅ Если есть изменения → увеличивает minor версию (1.0.0 → 1.1.0)
- ✅ Выводит инструкции для публикации

**2. Собрать и опубликовать:**
```bash
./gradlew clean build publishToMavenLocal
```

**3. Зафиксировать изменения:**
```bash
git add .
git commit -m "Update schema to v1.1.0-SNAPSHOT"
```

### Вручную

**Только скачать схему (без bump версии):**
```bash
./gradlew :codegen:downloadSchema
```

## 🔐 Настройка токена

Токен Stratz API нужен для introspection (скачивания схемы).

### Вариант 1: gradle.properties (локально)
```properties
# gradle.properties (добавлен в .gitignore)
stratzApiToken=YOUR_TOKEN_HERE
```

### Вариант 2: Environment variable
```bash
export STRATZ_API_TOKEN=your_token_here
./gradlew :codegen:downloadSchema
```

### Вариант 3: Command line
```bash
./gradlew :codegen:downloadSchema -PstratzApiToken=YOUR_TOKEN
```

> **⚠️ Важно:** Никогда не коммитьте токен в Git!

## 🏗️ Технологии

| Компонент | Версия | Описание |
|-----------|--------|----------|
| Netflix DGS Codegen | 8.3.0 | GraphQL → Java кодогенератор |
| Spring Boot | 3.4.1 | Framework для клиента |
| GraphQL Java | 22.3 | GraphQL engine |
| Jackson | 2.18.2 | JSON обработка |
| Java | 21 | Язык разработки |
| Gradle | 9.2.1 | Build система |

## 📊 Сгенерированные типы

DGS Codegen автоматически генерирует:
- **513 типов** из Stratz GraphQL схемы
- Query types: `DotaQuery`, `MatchType`, `PlayerType`, `LeagueType`, `TeamType`
- Input types для запросов
- Enums для справочников
- Builders для удобного создания объектов

### Type Mappings

| GraphQL | Java |
|---------|------|
| `Long` | `java.lang.Long` |
| `DateTime` | `java.time.OffsetDateTime` |
| `Decimal` | `java.math.BigDecimal` |
| `Guid` | `java.util.UUID` |
| `UShort` | `java.lang.Integer` |

## 🔧 Разработка

### Сборка проекта
```bash
./gradlew clean build
```

### Публикация в Maven Local
```bash
./gradlew publishToMavenLocal
```

### Проверка задач
```bash
./gradlew tasks --group codegen
```

Доступные задачи:
- `downloadSchema` - скачать схему из Stratz API
- `updateSchemaAndVersion` - обновить схему и версию автоматически
- `generateJava` - запустить DGS кодогенерацию

## 📝 Workflow

```mermaid
graph LR
    A[Stratz API] -->|introspection| B[downloadSchema]
    B -->|schema.graphqls| C[DGS Codegen]
    C -->|Java types| D[codegen module]
    D -->|dependency| E[client module]
    E -->|publishToMavenLocal| F[batrobot project]
```

## 🤝 Участие

1. Форкните репозиторий
2. Создайте feature branch (`git checkout -b feature/amazing-feature`)
3. Закоммитьте изменения (`git commit -m 'Add amazing feature'`)
4. Запушьте branch (`git push origin feature/amazing-feature`)
5. Откройте Pull Request

## 📄 Лицензия

MIT License

## 🔗 Полезные ссылки

- [Stratz API Documentation](https://docs.stratz.com/)
- [Netflix DGS Framework](https://netflix.github.io/dgs/)
- [GraphQL Java](https://www.graphql-java.com/)
- [Spring Boot](https://spring.io/projects/spring-boot)
