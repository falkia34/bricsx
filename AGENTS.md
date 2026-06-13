# AGENTS.md

## Documentation

- **[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)** - Clean Architecture design, layer responsibilities, DI patterns, data flow
- **[docs/DEVELOPMENT.md](docs/DEVELOPMENT.md)** - Build commands, code conventions, feature walkthrough, common pitfalls

## Project

Java CLI app for BRICS+ country currency exchange rates. Data source: [frankfurter.dev](https://api.frankfurter.dev/v2/rates).

BRICS countries: Brazil (BRL), China (CNY), South Africa (ZAR), Egypt (EGP), Ethiopia (ETB), India (INR), Indonesia (IDR), Iran (IRR), Russia (RUB), UAE (AED).

## Commands

```bash
./gradlew run          # Run the CLI app (all BRICS pairs, today, console output)
./gradlew run --args="-c BR,CN"                    # Two countries, today
./gradlew run --args="-c BR,CN,ZA -d 2025-01-15"   # Three countries, specific date
./gradlew run --args="-c BR,CN -r 2025-01-01..2025-01-31 -o json"
./gradlew run --args="-o csv"                      # All BRICS, CSV output
./gradlew build        # Compile + jar
./gradlew nativeCompile  # Build native executable (GraalVM)
./gradlew spotlessCheck  # Check code formatting
./gradlew spotlessApply  # Auto-fix code formatting
```

**Native executable**: After running `./gradlew nativeCompile`, the standalone binary is at `app/build/native/nativeCompile/bricsx.exe` (Windows). Run directly: `.\bricsx.exe -c BR,CN`

## CLI Options

| Long option    | Short | Description                                      | Default                    |
| -------------- | ----- | ------------------------------------------------ | -------------------------- |
| `--country`    | `-c`  | Comma-separated ISO 3166-1 alpha-2 codes (min 2) | **All 10 BRICS countries** |
| `--output`     | `-o`  | Output format: `csv`, `json`                     | Console (human-readable)   |
| `--date`       | `-d`  | Single date `yyyy-MM-dd`                         | Today                      |
| `--date-range` | `-r`  | Date range `yyyy-MM-dd..yyyy-MM-dd`              | None                       |

**Default behavior**: When `--country` is not specified, the app uses all 10 BRICS member countries (BR, CN, ZA, EG, ET, IN, ID, IR, RU, AE), generating 90 directional currency pairs (10×9).

`--date` and `--date-range` are mutually exclusive.

## Tech Stack

- Java 21, Gradle 9.2 (Kotlin DSL), version catalog at `gradle/libs.versions.toml`
- **picocli 4.7.7** for CLI parsing
- **Dagger 2.50** for DI
- **Vavr 1.0.1** for functional types (Either)
- **Jackson 2.16.1** for JSON (databind, datatype-jsr310, parameter-names)
- Guava 33.4.6-jre
- JUnit Jupiter 5.12.1
- **Spotless 7.0.2** with google-java-format 1.24.0 for code formatting
- **GraalVM Native Build Tools 0.10.6** for native compilation

## Architecture (Clean Architecture)

Package root: `dev.falkia34.bricsx`.

```
app/src/main/java/dev/falkia34/bricsx/
  domain/
    entities/       # Pure domain models (ExchangeRate, CountryCode, Pair, etc.)
    errors/         # Error types (Failure sealed interface)
    repositories/   # Interfaces only
  application/
    <feature>/      # Use cases per feature
  infrastructure/
    datasources/    # API clients (frankfurter.dev HTTP calls)
    dtos/           # Wire/response DTOs
    repositories/   # Repository implementations
  presentation/
    formatters/     # Output formatters (Console, CSV, JSON)
  di/
    *.java          # Dagger 2 @Module classes
  utils/
    *.java          # Utility classes (PairGenerator)
  App.java          # Main entry point (picocli command)
```

## DI Conventions (Dagger 2)

- Repository interfaces in `domain/repositories/`, implementations in `infrastructure/repositories/`
- Use `@Binds` in abstract `@Module` classes to bind impls to interfaces
- Use `@Provides` for concrete dependencies (HTTP clients, etc.)
- Single `@Component` with `@Singleton` scope for the CLI app
