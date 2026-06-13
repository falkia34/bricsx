package dev.falkia34.bricsx;

import dev.falkia34.bricsx.di.AppComponent;
import dev.falkia34.bricsx.di.DaggerAppComponent;
import dev.falkia34.bricsx.domain.entities.CountryCode;
import dev.falkia34.bricsx.domain.entities.ExchangeRate;
import dev.falkia34.bricsx.domain.errors.Failure;
import dev.falkia34.bricsx.presentation.formatters.OutputFormatter;
import dev.falkia34.bricsx.utils.PairGenerator;
import io.vavr.control.Either;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "bricsx", mixinStandardHelpOptions = true, version = "1.0.0")
public class App implements Callable<Integer> {

  @Option(
      names = {"-c", "--country"},
      description = "Comma-separated ISO 3166-1 alpha-2 country codes (min 2)",
      split = ",")
  private List<String> countries;

  @Option(
      names = {"-o", "--output"},
      description = "Output format: csv, json (default: console)")
  private String output;

  @Option(
      names = {"-d", "--date"},
      description = "Specific date (yyyy-MM-dd)")
  private String dateStr;

  @Option(
      names = {"-r", "--date-range"},
      description = "Date range (yyyy-MM-dd..yyyy-MM-dd)")
  private String dateRange;

  private CommandLine commandLine;

  public static void main(String[] args) {
    CommandLine cmd = new CommandLine(new App());
    int exitCode = cmd.execute(args);
    System.exit(exitCode);
  }

  @Override
  public Integer call() {
    commandLine = new CommandLine(this);

    if (!validateOutput()) {
      return 1;
    }

    List<CountryCode> countryCodes;
    try {
      countryCodes = parseCountries();
    } catch (IllegalArgumentException e) {
      System.err.println("Error: " + e.getMessage());
      commandLine.usage(System.err);
      return 1;
    }

    if (countryCodes.size() < 2) {
      System.err.println("Error: At least 2 country codes are required");
      commandLine.usage(System.err);
      return 1;
    }

    LocalDate date = null;
    if (dateStr != null) {
      try {
        date = LocalDate.parse(dateStr);
      } catch (DateTimeParseException e) {
        System.err.println("Error: Invalid date format '" + dateStr + "'. Expected: yyyy-MM-dd");
        commandLine.usage(System.err);
        return 1;
      }
    }

    LocalDate fromDate = null;
    LocalDate toDate = null;
    if (dateRange != null) {
      try {
        var parts = dateRange.split("\\.\\.");
        if (parts.length != 2) {
          System.err.println(
              "Error: Invalid date range format '"
                  + dateRange
                  + "'. Expected: yyyy-MM-dd..yyyy-MM-dd");
          commandLine.usage(System.err);
          return 1;
        }
        fromDate = LocalDate.parse(parts[0]);
        toDate = LocalDate.parse(parts[1]);
      } catch (DateTimeParseException e) {
        System.err.println(
            "Error: Invalid date range format '"
                + dateRange
                + "'. Expected: yyyy-MM-dd..yyyy-MM-dd");
        commandLine.usage(System.err);
        return 1;
      }
    }

    if (date != null && dateRange != null) {
      System.err.println("Error: --date and --date-range are mutually exclusive");
      commandLine.usage(System.err);
      return 1;
    }

    var pairs = PairGenerator.generate(countryCodes);

    AppComponent component = DaggerAppComponent.create();
    var useCase = component.getExchangeRatesUseCase();
    Either<Failure, List<ExchangeRate>> result;

    if (dateRange != null) {
      result = useCase.execute(pairs, fromDate, toDate);
    } else if (date != null) {
      result = useCase.execute(pairs, date);
    } else {
      result = useCase.execute(pairs);
    }

    return result.fold(
        failure -> {
          System.err.println("Error: " + failure);
          return 1;
        },
        rates -> {
          OutputFormatter.format(rates, output);
          return 0;
        });
  }

  private boolean validateOutput() {
    if (output == null) {
      return true;
    }
    if (!output.equalsIgnoreCase("csv") && !output.equalsIgnoreCase("json")) {
      System.err.println("Error: Invalid output format '" + output + "'. Expected: csv, json");
      commandLine.usage(System.err);
      return false;
    }
    return true;
  }

  private List<CountryCode> parseCountries() {
    if (countries == null || countries.isEmpty()) {
      return List.of(CountryCode.values());
    }

    List<CountryCode> result = new ArrayList<>();
    for (String code : countries) {
      String trimmed = code.trim();
      if (trimmed.isEmpty()) {
        continue;
      }
      try {
        result.add(CountryCode.fromAlpha2(trimmed));
      } catch (IllegalArgumentException e) {
        throw new IllegalArgumentException(
            "Unknown country code '"
                + trimmed
                + "'. Valid codes: BR, CN, ZA, EG, ET, IN, ID, IR, RU, AE");
      }
    }
    return result;
  }
}
