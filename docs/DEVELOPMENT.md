# Development Guide

## Prerequisites

- **Java 21** (JDK 21 or later)
- **Gradle 9.2** (wrapper included, no global install needed)

Verify setup:

```bash
java -version    # Should show 21.x
./gradlew --version
```

## Project Structure

```
BRICSx/
├── app/
│   ├── src/main/java/dev/falkia34/bricsx/
│   │   ├── domain/           # Entities, errors, repository interfaces
│   │   ├── application/      # Use cases
│   │   ├── infrastructure/   # API clients, DTOs, repo impls
│   │   ├── presentation/     # Output formatters
│   │   ├── di/               # Dagger 2 modules
│   │   ├── utils/            # Utility classes (PairGenerator)
│   │   └── App.java          # CLI entry point
│   └── src/test/java/        # Tests (future)
├── gradle/
│   └── libs.versions.toml    # Dependency versions
├── build.gradle.kts          # Root build config
└── settings.gradle.kts       # Multi-project settings
```

## Common Commands

### Build & Run

```bash
# Run the application (all BRICS pairs, today, console output)
./gradlew run

# Run with arguments
./gradlew run --args="-c BR,CN"
./gradlew run --args="-c BR,CN,ZA -d 2025-01-15"
./gradlew run --args="-c BR,CN -r 2025-01-01..2025-01-31 -o json"
./gradlew run --args="-o csv"

# Compile without running
./gradlew build

# Clean build artifacts
./gradlew clean
```

### Dependency Management

```bash
# View dependencies
./gradlew dependencies

# Refresh dependencies
./gradlew build --refresh-dependencies
```

## Code Conventions

### Package Naming

- Root: `dev.falkia34.bricsx`
- Domain: `dev.falkia34.bricsx.domain.entities`, `dev.falkia34.bricsx.domain.errors`, `dev.falkia34.bricsx.domain.repositories`
- Application: `dev.falkia34.bricsx.application`
- Infrastructure: `dev.falkia34.bricsx.infrastructure.datasources`, `dev.falkia34.bricsx.infrastructure.dtos`, `dev.falkia34.bricsx.infrastructure.repositories`
- Presentation: `dev.falkia34.bricsx.presentation.formatters`
- DI: `dev.falkia34.bricsx.di`
- Utils: `dev.falkia34.bricsx.utils`

### Class Naming

- **Entities**: `Currency`, `ExchangeRate`, `Failure`
- **Repository interfaces**: `<Entity>Repository` (e.g., `ExchangeRateRepository`)
- **Repository implementations**: `<Entity>RepositoryImpl`
- **Use cases**: `<Action><Entity>UseCase` (e.g., `GetExchangeRateUseCase`)
- **Data sources**: `<Service>DataSource` (e.g., `FrankfurterDataSource`)
- **DTOs**: `<Service>Response`, `<Service>Request` (e.g., `FrankfurterResponse`)
- **DI modules**: `<Layer>Module` (e.g., `RepositoryModule`, `DataSourceModule`)

### Method Naming

- Use cases: `execute(...)`
- Repository methods: `get<Entity>`, `list<Entity>s`, `add<Entity>`, `delete<Entity>`
- DTO mappers: `toDomain(...)`, `fromDomain(...)`

### File Organization

One public class per file. File name matches class name.

## CLI Usage

### Options

| Long option    | Short | Description                                      | Default                    |
| -------------- | ----- | ------------------------------------------------ | -------------------------- |
| `--country`    | `-c`  | Comma-separated ISO 3166-1 alpha-2 codes (min 2) | **All 10 BRICS countries** |
| `--output`     | `-o`  | Output format: `csv`, `json`                     | Console (human-readable)   |
| `--date`       | `-d`  | Single date `yyyy-MM-dd`                         | Today                      |
| `--date-range` | `-r`  | Date range `yyyy-MM-dd..yyyy-MM-dd`              | None                       |

**Default behavior**: When `--country` is not specified, the app uses all 10 BRICS member countries:

- Brazil (BR), China (CN), South Africa (ZA), Egypt (EG), Ethiopia (ET)
- India (IN), Indonesia (ID), Iran (IR), Russia (RU), UAE (AE)

This generates 90 directional currency pairs (10×9).

`--date` and `--date-range` are mutually exclusive.

### Examples

```bash
# All BRICS pairs, today, console output (default)
bricsx

# Two countries, today
bricsx -c BR,CN

# Three countries, specific date
bricsx -c BR,CN,ZA -d 2025-01-15

# Two countries, date range, JSON output
bricsx -c BR,CN -r 2025-01-01..2025-01-31 -o json

# All BRICS, date range, CSV output
bricsx -r 2025-01-01..2025-01-31 -o csv
```

### Pair Generation

Given N countries, the app generates all N\*(N-1) directional pairs. For `-c BR,CN,ZA`:

- BR → CN
- BR → ZA
- CN → BR
- CN → ZA
- ZA → BR
- ZA → CN

Each pair is queried separately using the API's `base`/`quotes` parameters.

### Output Formats

**Console** (default): Grouped by base currency, date printed once

```
2025-01-15

1 BRL
  1.23 CNY
  3.12 ZAR

1 CNY
  0.81 BRL
  2.54 ZAR
```

**JSON**: Array of rate objects (uses ISO 4217 currency codes)

```json
[
  { "base": "BRL", "target": "CNY", "rate": 1.23, "date": "2025-01-15" },
  { "base": "BRL", "target": "ZAR", "rate": 3.12, "date": "2025-01-15" }
]
```

**CSV**: Comma-separated values (uses ISO 4217 currency codes)

```csv
base,target,rate,date
BRL,CNY,1.23,2025-01-15
BRL,ZAR,3.12,2025-01-15
```

## Dependency Injection Patterns

### Binding Interfaces to Implementations

Use `@Binds` in abstract modules:

```java
@Module
public abstract class RepositoryModule {
    @Binds
    @Singleton
    public abstract ExchangeRateRepository bindExchangeRateRepository(
        ExchangeRateRepositoryImpl impl
    );
}
```

### Providing Concrete Dependencies

Use `@Provides` in concrete modules:

```java
@Module
public class DataSourceModule {
    @Provides
    @Singleton
    public static HttpClient provideHttpClient() {
        return HttpClient.newHttpClient();
    }

    @Provides
    @Singleton
    public static ObjectMapper provideObjectMapper() {
        return new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }
}
```

### Injecting Dependencies

Constructor injection with `@Inject`:

```java
@Singleton
public class GetExchangeRateUseCase {
    private final ExchangeRateRepository repository;

    @Inject
    public GetExchangeRateUseCase(ExchangeRateRepository repository) {
        this.repository = repository;
    }
}
```

## Error Handling

Use `Either<Failure, T>` pattern from [Vavr](https://www.vavr.io/):

```java
import io.vavr.control.Either;

// Success
return Either.right(exchangeRate);

// Failure
return Either.left(new Failure.NetworkError("Connection timeout"));
```

Handle in CLI:

```java
result.fold(
    failure -> {
        System.err.println("Error: " + failure.message());
        return 1;
    },
    success -> {
        System.out.println(success);
        return 0;
    }
);
```

Access values:

```java
if (result.isLeft()) {
    Failure error = result.getLeft();  // Get the error
}
List<ExchangeRate> rates = result.get();  // Get the success value (Right)
```

## Working with frankfurter.dev API

### Base URL

```
https://api.frankfurter.dev/v2
```

### Response Format (v2)

The API returns an array of `Rate` objects:

```json
[
  { "date": "2024-01-15", "base": "EUR", "quote": "USD", "rate": 1.089 },
  { "date": "2024-01-15", "base": "EUR", "quote": "GBP", "rate": 0.8623 }
]
```

### Endpoints

**Latest rates** (default base: EUR):

```
GET /v2/rates?base=BRL&quotes=CNY,ZAR
```

**Specific date**:

```
GET /v2/rates?base=BRL&quotes=CNY&date=2025-01-15
```

**Date range** (use `from`/`to`, not `start_date`/`end_date`):

```
GET /v2/rates?base=BRL&quotes=CNY&from=2025-01-01&to=2025-01-31
```

**Single pair**:

```
GET /v2/rate/BRL/CNY
```

### Query Parameters

| Parameter | Description                      | Notes                               |
| --------- | -------------------------------- | ----------------------------------- |
| `base`    | Base currency                    | Default: EUR                        |
| `quotes`  | Comma-separated quote currencies |                                     |
| `date`    | Specific date (YYYY-MM-DD)       | Mutually exclusive with `from`/`to` |
| `from`    | Start of date range (YYYY-MM-DD) |                                     |
| `to`      | End of date range (YYYY-MM-DD)   | Defaults to today                   |
| `group`   | Downsample: `week` or `month`    | Only for date ranges                |

### Supported BRICS Currencies

| Country      | Alpha-2 | Currency Code | Notes                |
| ------------ | ------- | ------------- | -------------------- |
| Brazil       | BR      | BRL           |                      |
| China        | CN      | CNY           |                      |
| South Africa | ZA      | ZAR           |                      |
| Egypt        | EG      | EGP           |                      |
| Ethiopia     | ET      | ETB           |                      |
| India        | IN      | INR           |                      |
| Indonesia    | ID      | IDR           |                      |
| Iran         | IR      | IRR           | May not be available |
| Russia       | RU      | RUB           | May be suspended     |
| UAE          | AE      | AED           |                      |

### Rate Limits

No official quotas. Requests are rate-limited to prevent abuse. Cache responses when possible.

## Adding Dependencies

Edit `gradle/libs.versions.toml`:

```toml
[versions]
jackson = "2.16.1"
vavr = "1.0.1"

[libraries]
jackson-databind = { module = "com.fasterxml.jackson.core:jackson-databind", version.ref = "jackson" }
jackson-datatype-jsr310 = { module = "com.fasterxml.jackson.datatype:jackson-datatype-jsr310", version.ref = "jackson" }
jackson-parameter-names = { module = "com.fasterxml.jackson.module:jackson-module-parameter-names", version.ref = "jackson" }
vavr = { module = "io.vavr:vavr", version.ref = "vavr" }
```

Then in `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation(libs.jackson.databind)
    implementation(libs.jackson.datatype.jsr310)
    implementation(libs.jackson.parameter.names)
    implementation(libs.vavr)
}
```

## Common Pitfalls

### 1. Forgetting to update AppComponent

When adding a new use case, you must expose it in `AppComponent`:

```java
public interface AppComponent {
    GetNewFeatureUseCase getNewFeatureUseCase();  // Add this
}
```

### 2. Missing @Singleton scope

Always use `@Singleton` for repositories, data sources, and use cases to avoid creating multiple instances.

### 3. Not handling Either properly

Always use `fold()` to handle both success and failure cases:

```java
result.fold(
    failure -> { /* handle error */ },
    success -> { /* handle success */ }
);
```

### 4. Blocking the main thread

This is a CLI app, so blocking is acceptable. But if you add async operations later, use `CompletableFuture` instead of blocking.

### 5. Hardcoding currency codes

Use the `CountryCode` enum instead of raw strings:

```java
// Bad
String base = "BRL";

// Good
CountryCode base = CountryCode.fromAlpha2("BR");
String currencyCode = base.currencyCode(); // "BRL"
```

## Debugging

### Enable verbose Gradle output

```bash
./gradlew run --info
```

### Debug Dagger code generation

```bash
./gradlew build --debug
```

Generated Dagger code is in:

```
app/build/generated/source/apt/main/dev/falkia34/bricsx/di/
```

### Test API calls directly

```bash
curl "https://api.frankfurter.dev/v2/rates?base=USD&symbols=BRL,CNY,ZAR"
```

## IDE Setup

### IntelliJ IDEA

1. Import as Gradle project
2. Set JDK 21 in Project Structure
3. Enable annotation processing for Dagger
4. Install Lombok plugin (if using)

### VS Code

1. Install Extension Pack for Java
2. Install Gradle for Java extension
3. Install Google Java Format extension (produces same output as Spotless)
4. Set `java.jdt.ls.java.home` to JDK 21
5. Enable annotation processing in settings

Recommended extensions are defined in `.vscode/extensions.json`.

## Git Workflow

### Branch naming

- `feature/<name>`: New features
- `fix/<name>`: Bug fixes
- `refactor/<name>`: Code refactoring
- `docs/<name>`: Documentation updates

### Commit messages

Follow conventional commits:

```
feat: add historical rates feature
fix: handle network timeout correctly
refactor: simplify currency validation
docs: update ARCHITECTURE.md
```

## Performance Considerations

1. **Cache API responses**: Store rates in memory or file cache
2. **Batch requests**: Fetch multiple currencies in one call
3. **Use connection pooling**: Configure HttpClient for reuse
4. **Lazy initialization**: Only fetch data when needed

## Future Enhancements

- [ ] Add caching layer (in-memory or file-based)
- [ ] Support multiple base currencies in one command
- [ ] Add currency conversion calculator
- [ ] Interactive mode with REPL
- [ ] Export to CSV/JSON
- [ ] Rate change alerts
- [ ] Historical trend analysis
