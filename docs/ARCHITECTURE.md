# Architecture

BRICSx follows **Clean Architecture** principles for a Java CLI context.

## Overview

```mermaid
flowchart TD
    subgraph cli["CLI Layer"]
        A["picocli commands"]
    end
    subgraph app["Application Layer"]
        B["Use Cases - orchestrate domain logic"]
    end
    subgraph domain["Domain Layer"]
        C["Entities, Repository Interfaces, Business Rules"]
    end
    subgraph infra["Infrastructure Layer"]
        D["Repository Impls, API Clients, DTOs, External Services"]
    end
    cli --> app
    app --> domain
    domain --> infra
```

## Package Structure

```
dev.falkia34.bricsx/
├── domain/
│   ├── entities/           # Pure domain models
│   │   ├── CountryCode.java        # Enum: alpha-2 → currency code mapping
│   │   ├── ExchangeRate.java       # Single rate between two countries
│   │   ├── ExchangeRateSeries.java # Rate over a date range
│   │   └── Pair.java               # Generic pair record
│   ├── errors/             # Error types
│   │   └── Failure.java            # Sealed error hierarchy
│   └── repositories/       # Interfaces only
│       └── ExchangeRateRepository.java
│
├── application/            # Use cases
│   └── GetExchangeRatesUseCase.java  # Orchestrates pair generation + fetching
│
├── infrastructure/
│   ├── datasources/        # API clients
│   │   └── FrankfurterDataSource.java
│   ├── dtos/               # Wire/response DTOs (match v2 API)
│   │   └── RateDto.java
│   └── repositories/       # Repository implementations
│       └── ExchangeRateRepositoryImpl.java
│
├── presentation/
│   └── formatters/         # Output formatters
│       ├── OutputFormatter.java
│       ├── ConsoleFormatter.java
│       ├── CsvFormatter.java
│       └── JsonFormatter.java
│
├── di/                     # Dagger 2 modules
│   ├── AppModule.java
│   ├── DataSourceModule.java
│   ├── RepositoryModule.java
│   └── AppComponent.java
│
├── utils/                  # Utility classes
│   └── PairGenerator.java          # Generates all N*(N-1) pairs
│
└── App.java                # Main entry point (picocli command)
```

## CLI Specification

### Options

| Long option    | Short | Description                                      | Default                    |
| -------------- | ----- | ------------------------------------------------ | -------------------------- |
| `--country`    | `-c`  | Comma-separated ISO 3166-1 alpha-2 codes (min 2) | **All 10 BRICS countries** |
| `--output`     | `-o`  | Output format: `csv`, `json`                     | Console (human-readable)   |
| `--date`       | `-d`  | Single date `yyyy-MM-dd`                         | Today                      |
| `--date-range` | `-r`  | Date range `yyyy-MM-dd..yyyy-MM-dd`              | None                       |

**Important**: When `--country` is not specified, the app defaults to all 10 BRICS member countries:

- Brazil (BR), China (CN), South Africa (ZA), Egypt (EG), Ethiopia (ET)
- India (IN), Indonesia (ID), Iran (IR), Russia (RU), UAE (AE)

This generates 90 directional currency pairs (10×9).

`--date` and `--date-range` are mutually exclusive.

### Country-to-currency mapping

Users provide ISO 3166-1 alpha-2 codes; the app maps to ISO 4217 currency codes for the API:

| Country      | Alpha-2 | Currency |
| ------------ | ------- | -------- |
| Brazil       | BR      | BRL      |
| China        | CN      | CNY      |
| South Africa | ZA      | ZAR      |
| Egypt        | EG      | EGP      |
| Ethiopia     | ET      | ETB      |
| India        | IN      | INR      |
| Indonesia    | ID      | IDR      |
| Iran         | IR      | IRR      |
| Russia       | RU      | RUB      |
| UAE          | AE      | AED      |

### Pair generation

Given N countries, generate all N\*(N-1) directional pairs. For example `-c BR,CN,ZA` produces:

- BR → CN
- BR → ZA
- CN → BR
- CN → ZA
- ZA → BR
- ZA → CN

Each pair is queried using the API's `base`/`quotes` parameters, so both directions are fetched separately.

### Default behavior (no arguments)

Running `bricsx` with no arguments fetches latest rates for all 10 BRICS countries (45 pairs) for today's date.

### Usage examples

```bash
# All BRICS pairs, today, console output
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

## Layer Responsibilities

### Domain Layer

**Entities** (`domain/entities/`)

- Pure Java records or classes
- No framework dependencies
- Represent core business concepts

Example:

```java
public enum CountryCode {
    BR("BRL", "Brazil", "Brazilian Real"),
    CN("CNY", "China", "Chinese Yuan"),
    ZA("ZAR", "South Africa", "South African Rand"),
    EG("EGP", "Egypt", "Egyptian Pound"),
    ET("ETB", "Ethiopia", "Ethiopian Birr"),
    IN("INR", "India", "Indian Rupee"),
    ID("IDR", "Indonesia", "Indonesian Rupiah"),
    IR("IRR", "Iran", "Iranian Rial"),
    RU("RUB", "Russia", "Russian Ruble"),
    AE("AED", "UAE", "UAE Dirham");

    private final String currencyCode;
    private final String countryName;
    private final String currencyName;

    public String currencyCode() { return currencyCode; }
}

public record ExchangeRate(
    CountryCode base,
    CountryCode target,
    BigDecimal rate,
    LocalDate date
) {}

public record ExchangeRateSeries(
    CountryCode base,
    CountryCode target,
    List<ExchangeRate> rates
) {}

public record Pair<A, B>(A first, B second) {}
```

**Errors** (`domain/errors/`)

- Sealed interface hierarchy for type-safe error modeling

```java
public sealed interface Failure {
    record NetworkError(String message) implements Failure {}
    record InvalidCountry(String code) implements Failure {}
    record ApiError(int status, String message) implements Failure {}
    record ParseError(String message) implements Failure {}
    record InvalidDateRange(String message) implements Failure {}
}
```

**Repository Interfaces** (`domain/repositories/`)

- Define contracts for data access
- Return `Either<Failure, T>` for error handling
- No implementation details

Example:

```java
public interface ExchangeRateRepository {
    Either<Failure, List<ExchangeRate>> getLatestRates(
        CountryCode base,
        List<CountryCode> quotes
    );

    Either<Failure, List<ExchangeRate>> getRatesForDate(
        CountryCode base,
        List<CountryCode> quotes,
        LocalDate date
    );

    Either<Failure, List<ExchangeRate>> getRatesForDateRange(
        CountryCode base,
        List<CountryCode> quotes,
        LocalDate from,
        LocalDate to
    );
}
```

### Application Layer

**Use Cases** (`application/`)

- Orchestrate domain logic
- Single responsibility per class
- Inject repository interfaces
- Return `Either<Failure, T>` (from Vavr)

Example:

```java
@Singleton
public class GetExchangeRatesUseCase {
    private final ExchangeRateRepository repository;

    @Inject
    public GetExchangeRatesUseCase(ExchangeRateRepository repository) {
        this.repository = repository;
    }

    // Fetch latest rates for all pairs
    public Either<Failure, List<ExchangeRate>> execute(
        List<Pair<CountryCode, CountryCode>> pairs
    ) {
        var allRates = new ArrayList<ExchangeRate>();
        for (var pair : pairs) {
            var result = repository.getLatestRates(
                pair.first(),
                List.of(pair.second())
            );
            if (result.isLeft()) {
                return Either.left(result.getLeft());
            }
            allRates.addAll(result.get());
        }
        return Either.right(allRates);
    }

    // Fetch rates for a specific date
    public Either<Failure, List<ExchangeRate>> execute(
        List<Pair<CountryCode, CountryCode>> pairs,
        LocalDate date
    ) { ... }

    // Fetch rates for a date range
    public Either<Failure, List<ExchangeRate>> execute(
        List<Pair<CountryCode, CountryCode>> pairs,
        LocalDate from,
        LocalDate to
    ) { ... }
}
```

### Infrastructure Layer

**Data Sources** (`infrastructure/datasources/`)

- HTTP clients for external APIs
- Handle network communication
- Return DTOs matching the API's v2 response format

The frankfurter.dev v2 API returns an array of `Rate` objects:

```json
[
  { "date": "2024-01-15", "base": "EUR", "quote": "USD", "rate": 1.089 },
  { "date": "2024-01-15", "base": "EUR", "quote": "GBP", "rate": 0.8623 }
]
```

Key query parameters:

- `base` - base currency (default: EUR)
- `quotes` - comma-separated quote currencies
- `date` - specific date (YYYY-MM-DD), mutually exclusive with `from`/`to`
- `from` / `to` - date range (YYYY-MM-DD)

Example:

```java
@Singleton
public class FrankfurterDataSource {
    private final HttpClient httpClient;
    private final ObjectMapper mapper;
    private static final String BASE_URL = "https://api.frankfurter.dev/v2";

    @Inject
    public FrankfurterDataSource(HttpClient httpClient, ObjectMapper mapper) {
        this.httpClient = httpClient;
        this.mapper = mapper;
    }

    // GET /v2/rates?base={base}&quotes={quotes}
    public List<RateDto> getLatestRates(String base, List<String> quotes)
        throws IOException { ... }

    // GET /v2/rates?base={base}&quotes={quotes}&date={date}
    public List<RateDto> getRatesForDate(String base, List<String> quotes,
        LocalDate date) throws IOException { ... }

    // GET /v2/rates?base={base}&quotes={quotes}&from={from}&to={to}
    public List<RateDto> getRatesForDateRange(String base, List<String> quotes,
        LocalDate from, LocalDate to) throws IOException { ... }
}
```

**DTOs** (`infrastructure/dtos/`)

- Match API v2 response structure directly
- Jackson annotations for deserialization
- Mapper methods to convert to domain entities

Example:

```java
// Matches the v2 Rate schema exactly
public record RateDto(
    String date,
    String base,
    String quote,
    BigDecimal rate
) {
    public ExchangeRate toDomain() {
        return new ExchangeRate(
            CountryCode.fromCurrencyCode(base),
            CountryCode.fromCurrencyCode(quote),
            rate,
            LocalDate.parse(date)
        );
    }
}
```

**Repository Implementations** (`infrastructure/repositories/`)

- Implement domain repository interfaces
- Use data sources to fetch data
- Map DTOs to domain entities
- Handle errors and convert to `Failure`
- Generate all currency pairs from the country list and call the data source for each pair

Example:

```java
@Singleton
public class ExchangeRateRepositoryImpl implements ExchangeRateRepository {
    private final FrankfurterDataSource dataSource;

    @Inject
    public ExchangeRateRepositoryImpl(FrankfurterDataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Either<Failure, List<ExchangeRate>> getLatestRates(
        CountryCode base,
        List<CountryCode> quotes
    ) {
        try {
            var quoteCodes = quotes.stream()
                .map(CountryCode::currencyCode).toList();
            var dtos = dataSource.getLatestRates(base.currencyCode(), quoteCodes);
            return Either.right(
                dtos.stream().map(RateDto::toDomain).toList()
            );
        } catch (IOException e) {
            return Either.left(new Failure.NetworkError(e.getMessage()));
        }
    }
}
```

### Presentation Layer

**Formatters** (`presentation/formatters/`)

- Strategy pattern for output formatting
- Console: grouped by base currency, date printed once
- JSON: RFC 8259 compliant, pretty-printed with 2-space indent
- CSV: header row with `base,target,rate,date` columns
- JSON and CSV output use ISO 4217 currency codes (BRL, CNY, etc.)

### DI Layer

**Modules** (`di/`)

- `RepositoryModule`: Bind repository interfaces to implementations
- `DataSourceModule`: Provide data sources
- `AppModule`: Provide shared dependencies (HttpClient, ObjectMapper)

Example:

```java
@Module
public abstract class RepositoryModule {
    @Binds
    @Singleton
    public abstract ExchangeRateRepository bindExchangeRateRepository(
        ExchangeRateRepositoryImpl impl
    );
}

@Module
public class DataSourceModule {
    @Provides
    @Singleton
    public static FrankfurterDataSource provideFrankfurterDataSource(
        HttpClient httpClient,
        ObjectMapper mapper
    ) {
        return new FrankfurterDataSource(httpClient, mapper);
    }
}
```

**Component** (`di/AppComponent.java`)

- Single `@Component` with `@Singleton` scope
- Entry point for the DI graph
- Provides use cases to the CLI layer

Example:

```java
@Singleton
@Component(modules = {
    AppModule.class,
    DataSourceModule.class,
    RepositoryModule.class
})
public interface AppComponent {
    GetExchangeRatesUseCase getExchangeRatesUseCase();
}
```

### Utils

**PairGenerator** (`utils/`)

- Generates all N*(N-1) directional currency pairs from a list of countries
- Pure utility class with no dependencies

### CLI Layer

**App.java**

- picocli `@Command` annotation
- Build the DI graph via `DaggerAppComponent`
- Inject use cases
- Parse CLI arguments and invoke use cases
- Format and display results (console, CSV, JSON)

Example:

```java
@Command(name = "bricsx", mixinStandardHelpOptions = true, version = "1.0")
public class App implements Callable<Integer> {

    @Option(names = {"-c", "--country"},
        description = "Comma-separated ISO 3166-1 alpha-2 country codes (min 2)",
        split = ",")
    private List<String> countries;

    @Option(names = {"-o", "--output"},
        description = "Output format: csv, json (default: console)")
    private String output;

    @Option(names = {"-d", "--date"},
        description = "Specific date (yyyy-MM-dd)")
    private LocalDate date;

    @Option(names = {"-r", "--date-range"},
        description = "Date range (yyyy-MM-dd..yyyy-MM-dd)")
    private String dateRange;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new App()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public Integer call() throws Exception {
        // 1. Build DI graph
        AppComponent component = DaggerAppComponent.create();

        // 2. Resolve countries (default: all BRICS)
        var countryCodes = (countries == null)
            ? List.of(CountryCode.values())
            : countries.stream()
                .map(CountryCode::fromAlpha2)
                .toList();

        // 3. Generate all pairs
        var pairs = PairGenerator.generate(countryCodes);

        // 4. Invoke use case
        var useCase = component.getExchangeRatesUseCase();
        var result = useCase.execute(pairs, date, parseDateRange(dateRange));

        // 5. Format output
        return result.fold(
            failure -> { System.err.println("Error: " + failure); return 1; },
            rates -> {
                OutputFormatter.format(rates, output);
                return 0;
            }
        );
    }
}
```

## Data Flow

```mermaid
flowchart TD
    A[User invokes CLI: bricsx -c BR,CN,ZA -d 2025-01-15 -o json] --> B[picocli parses arguments, creates App instance]
    B --> C[App builds DI graph: DaggerAppComponent.create]
    C --> D[App resolves countries: BR,CN,ZA → CountryCode enum values]
    D --> E[App generates all pairs: BR→CN, BR→ZA, CN→ZA]
    E --> F[App invokes use case with pairs + date + output format]
    F --> G[Use case calls repository for each pair]
    G --> H[Repository impl calls data source: getRatesForDate BRL, CNY/ZAR, date]
    H --> I[Data source makes HTTP call: GET /v2/rates?base=BRL&quotes=CNY,ZAR&date=2025-01-15]
    I --> J[API returns JSON array → deserialized to List of RateDto]
    J --> K[DTOs mapped to domain ExchangeRate entities]
    K --> L[Result wrapped in Either Failure, List of ExchangeRate]
    L --> M[Flows back through layers to CLI]
    M --> N[OutputFormatter formats as JSON and prints to stdout]
```

## Error Handling

Use `Either<Failure, T>` pattern from [Vavr](https://www.vavr.io/):

- `Left<Failure>` for errors (access via `getLeft()`)
- `Right<T>` for success (access via `get()`)

Failure types:

- `NetworkError`: HTTP/connection failures
- `InvalidCountry`: Unsupported country code
- `ApiError`: API returned error status
- `ParseError`: Failed to parse API response
- `InvalidDateRange`: Invalid date range format

## Dependencies

- **picocli 4.7.7**: CLI parsing and help generation
- **Dagger 2.50**: Compile-time dependency injection
- **Vavr 1.0.1**: Functional programming (Either type for error handling)
- **Jackson 2.16.1**: JSON serialization/deserialization (databind, datatype-jsr310, parameter-names)
- **Guava 33.4.6-jre**: Utility libraries
- **JUnit Jupiter 5.12.1**: Testing
- **Spotless 7.0.2**: Code formatting with google-java-format 1.24.0
- **GraalVM Native Build Tools 0.10.6**: Native executable compilation

## Key Design Decisions

1. **No presentation layer**: picocli commands directly interact with use cases
2. **Dagger 2**: Compile-time dependency injection for Java CLI
3. **Synchronous HTTP**: No coroutines needed for CLI
4. **Vavr Either pattern**: Explicit error handling without exceptions
5. **Record types**: Immutable domain entities (Java 21 feature)
6. **Sealed interfaces**: Type-safe error modeling
7. **Country code enum**: Users provide ISO 3166-1 alpha-2 codes; mapped to ISO 4217 currency codes internally
8. **Pair generation**: N countries → N*(N-1) directional pairs, queried in both directions
9. **Output formatters**: Strategy pattern for console/CSV/JSON output in `presentation/formatters/`
10. **frankfurter.dev v2 API**: Returns array of `{ date, base, quote, rate }` objects
11. **Native executable**: GraalVM native-image for fast startup (~360ms)
