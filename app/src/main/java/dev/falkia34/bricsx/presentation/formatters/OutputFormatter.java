package dev.falkia34.bricsx.presentation.formatters;

import dev.falkia34.bricsx.domain.entities.ExchangeRate;
import java.util.List;

public final class OutputFormatter {
  private OutputFormatter() {}

  public static void format(List<ExchangeRate> rates, String format) {
    if (format == null || format.equalsIgnoreCase("console")) {
      ConsoleFormatter.format(rates);
    } else if (format.equalsIgnoreCase("csv")) {
      CsvFormatter.format(rates);
    } else if (format.equalsIgnoreCase("json")) {
      JsonFormatter.format(rates);
    } else {
      ConsoleFormatter.format(rates);
    }
  }
}
