# BRICSx - BRICS+ Currency Exchange CLI

A command-line tool for fetching real-time and historical currency exchange rates between BRICS+ countries.

## Features

- Fetch exchange rates for all 10 BRICS+ countries
- Support for single date and date range queries
- Multiple output formats: console (default), CSV, JSON
- Native executable with fast startup (~360ms)
- Clean Architecture with dependency injection
- Type-safe error handling with Vavr Either

## Supported Countries

| Code | Country      | Currency |
| ---- | ------------ | -------- |
| BR   | Brazil       | BRL      |
| CN   | China        | CNY      |
| ZA   | South Africa | ZAR      |
| EG   | Egypt        | EGP      |
| ET   | Ethiopia     | ETB      |
| IN   | India        | INR      |
| ID   | Indonesia    | IDR      |
| IR   | Iran         | IRR      |
| RU   | Russia       | RUB      |
| AE   | UAE          | AED      |

## Prerequisites

- Java 21 or higher
- GraalVM (optional, for native compilation)

## Development

### Code Formatting

The project uses Spotless with google-java-format. Code is automatically formatted on build.

```bash
# Check formatting
./gradlew spotlessCheck

# Apply formatting
./gradlew spotlessApply
```

### IDE Setup

For VS Code, install the recommended extensions from `.vscode/extensions.json`:

- Java Extension Pack

## Build

```bash
# Build the application
./gradlew build

# Run tests
./gradlew test

# Check code formatting
./gradlew spotlessCheck

# Apply code formatting
./gradlew spotlessApply

# Build native executable
./gradlew nativeCompile
```

## Usage

### Run with Gradle

```bash
# All BRICS countries, today's rates
./gradlew run

# Specific countries
./gradlew run --args="-c BR,CN"

# Specific date
./gradlew run --args="-c BR,CN -d 2025-01-15"

# Date range
./gradlew run --args="-c BR,CN -r 2025-01-01..2025-01-31"

# JSON output
./gradlew run --args="-c BR,CN -o json"

# CSV output
./gradlew run --args="-c BR,CN -o csv"
```

### Run Native Executable

```bash
# Build native executable
./gradlew nativeCompile

# Run
./app/build/native/nativeCompile/bricsx.exe -c BR,CN
```

### CLI Options

| Option         | Short | Description                           | Default                |
| -------------- | ----- | ------------------------------------- | ---------------------- |
| `--country`    | `-c`  | Comma-separated country codes (min 2) | All 10 BRICS countries |
| `--date`       | `-d`  | Specific date (yyyy-MM-dd)            | Today                  |
| `--date-range` | `-r`  | Date range (yyyy-MM-dd..yyyy-MM-dd)   | None                   |
| `--output`     | `-o`  | Output format: `csv`, `json`          | Console                |

**Note:** `--date` and `--date-range` are mutually exclusive.

## Output Examples

### Console (Default)

```
2026-06-13

1 BRL
  1.3226 CNY
  3.1941 ZAR

1 CNY
  0.75611 BRL
  2.4151 ZAR
```

### JSON

```json
[
  {
    "base": "BRL",
    "target": "CNY",
    "rate": 1.3226,
    "date": "2026-06-13"
  },
  {
    "base": "CNY",
    "target": "BRL",
    "rate": 0.75611,
    "date": "2026-06-13"
  }
]
```

### CSV

```csv
base,target,rate,date
BRL,CNY,1.3226,2026-06-13
CNY,BRL,0.75611,2026-06-13
```

## Architecture

The project follows Clean Architecture principles:

```
app/src/main/java/dev/falkia34/bricsx/
├── domain/
│   ├── entities/     # Domain models (ExchangeRate, CountryCode, etc.)
│   ├── errors/       # Error types (Failure)
│   └── repositories/ # Repository interfaces
├── application/
│   └── usecases/     # Business logic (GetExchangeRatesUseCase)
├── infrastructure/
│   ├── datasources/  # API clients (FrankfurterDataSource)
│   ├── dtos/         # Data transfer objects
│   └── repositories/ # Repository implementations
├── presentation/
│   └── formatters/   # Output formatters (Console, CSV, JSON)
├── di/               # Dagger 2 dependency injection
└── utils/            # Utility classes (PairGenerator)
```

## Tech Stack

- **Java 21** - Core language
- **Gradle 9.2** - Build system with Kotlin DSL
- **picocli 4.7.7** - CLI framework
- **Dagger 2** - Dependency injection
- **Vavr 1.0.1** - Functional programming (Either type)
- **Jackson 2.16.1** - JSON serialization
- **Guava 33.4.6-jre** - Utility libraries
- **Spotless 7.0.2** - Code formatting with google-java-format
- **GraalVM Native Build Tools 0.10.6** - Native compilation

## Data Source

Exchange rates are fetched from [frankfurter.dev](https://api.frankfurter.dev/v2/rates) API.

## License

See [LICENSE](LICENSE) file for details.
