package dev.falkia34.bricsx.domain.repositories;

import dev.falkia34.bricsx.domain.entities.CountryCode;
import dev.falkia34.bricsx.domain.entities.ExchangeRate;
import dev.falkia34.bricsx.domain.errors.Failure;
import io.vavr.control.Either;
import java.time.LocalDate;
import java.util.List;

public interface ExchangeRateRepository {
  Either<Failure, List<ExchangeRate>> getLatestRates(CountryCode base, List<CountryCode> quotes);

  Either<Failure, List<ExchangeRate>> getRatesForDate(
      CountryCode base, List<CountryCode> quotes, LocalDate date);

  Either<Failure, List<ExchangeRate>> getRatesForDateRange(
      CountryCode base, List<CountryCode> quotes, LocalDate from, LocalDate to);
}
