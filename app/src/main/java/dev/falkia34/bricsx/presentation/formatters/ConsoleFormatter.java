package dev.falkia34.bricsx.presentation.formatters;

import dev.falkia34.bricsx.domain.entities.ExchangeRate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class ConsoleFormatter {
  private ConsoleFormatter() {}

  public static void format(List<ExchangeRate> rates) {
    if (rates.isEmpty()) {
      return;
    }

    Map<java.time.LocalDate, List<ExchangeRate>> byDate =
        rates.stream()
            .collect(
                Collectors.groupingBy(ExchangeRate::date, LinkedHashMap::new, Collectors.toList()));

    boolean firstDate = true;
    for (var dateEntry : byDate.entrySet()) {
      if (!firstDate) {
        System.out.println();
      }
      firstDate = false;

      System.out.println(dateEntry.getKey());
      System.out.println();

      Map<String, List<ExchangeRate>> grouped =
          dateEntry.getValue().stream()
              .collect(
                  Collectors.groupingBy(
                      r -> r.base().name(), LinkedHashMap::new, Collectors.toList()));

      for (var entry : grouped.entrySet()) {
        var first = entry.getValue().get(0);
        System.out.printf("1 %s%n", first.base().currencyCode());
        for (var rate : entry.getValue()) {
          System.out.printf("  %s %s%n", rate.rate().toPlainString(), rate.target().currencyCode());
        }
        System.out.println();
      }
    }
  }
}
