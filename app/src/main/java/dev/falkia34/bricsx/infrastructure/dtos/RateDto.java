package dev.falkia34.bricsx.infrastructure.dtos;

import dev.falkia34.bricsx.domain.entities.CountryCode;
import dev.falkia34.bricsx.domain.entities.ExchangeRate;
import java.math.BigDecimal;
import java.time.LocalDate;

public record RateDto(String date, String base, String quote, BigDecimal rate) {
  public ExchangeRate toDomain() {
    return new ExchangeRate(
        CountryCode.fromCurrencyCode(base),
        CountryCode.fromCurrencyCode(quote),
        rate,
        LocalDate.parse(date));
  }
}
