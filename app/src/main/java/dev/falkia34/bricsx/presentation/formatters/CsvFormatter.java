package dev.falkia34.bricsx.presentation.formatters;

import dev.falkia34.bricsx.domain.entities.ExchangeRate;
import java.util.List;

public final class CsvFormatter {
  private CsvFormatter() {}

  public static void format(List<ExchangeRate> rates) {
    System.out.println("base,target,rate,date");
    for (var rate : rates) {
      System.out.printf(
          "%s,%s,%s,%s%n",
          rate.base().currencyCode(),
          rate.target().currencyCode(),
          rate.rate().toPlainString(),
          rate.date());
    }
  }
}
