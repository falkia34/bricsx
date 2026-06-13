package dev.falkia34.bricsx.presentation.formatters;

import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.core.util.Separators;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import dev.falkia34.bricsx.domain.entities.ExchangeRate;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class JsonFormatter {
  private static final ObjectMapper MAPPER =
      new ObjectMapper()
          .registerModule(new JavaTimeModule())
          .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
          .setDefaultPrettyPrinter(createPrettyPrinter());

  private JsonFormatter() {}

  private static DefaultPrettyPrinter createPrettyPrinter() {
    var indenter = new DefaultIndenter("  ", "\n");
    var separators =
        new Separators(
            " ",
            ':',
            Separators.Spacing.AFTER,
            ',',
            Separators.Spacing.NONE,
            ',',
            Separators.Spacing.NONE);
    var printer = new DefaultPrettyPrinter(separators);
    printer.indentArraysWith(indenter);
    printer.indentObjectsWith(indenter);
    return printer;
  }

  public static void format(List<ExchangeRate> rates) {
    try {
      var records =
          rates.stream()
              .map(
                  r ->
                      new JsonRecord(
                          r.base().currencyCode(), r.target().currencyCode(), r.rate(), r.date()))
              .toList();
      System.out.println(MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(records));
    } catch (Exception e) {
      System.err.println("Failed to serialize JSON: " + e.getMessage());
    }
  }

  private record JsonRecord(String base, String target, BigDecimal rate, LocalDate date) {}
}
