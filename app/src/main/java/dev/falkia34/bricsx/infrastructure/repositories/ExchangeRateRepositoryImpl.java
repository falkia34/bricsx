package dev.falkia34.bricsx.infrastructure.repositories;

import dev.falkia34.bricsx.domain.entities.CountryCode;
import dev.falkia34.bricsx.domain.entities.ExchangeRate;
import dev.falkia34.bricsx.domain.errors.Failure;
import dev.falkia34.bricsx.domain.repositories.ExchangeRateRepository;
import dev.falkia34.bricsx.infrastructure.datasources.FrankfurterDataSource;
import dev.falkia34.bricsx.infrastructure.dtos.RateDto;
import io.vavr.control.Either;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class ExchangeRateRepositoryImpl implements ExchangeRateRepository {
  private final FrankfurterDataSource dataSource;

  @Inject
  public ExchangeRateRepositoryImpl(FrankfurterDataSource dataSource) {
    this.dataSource = dataSource;
  }

  @Override
  public Either<Failure, List<ExchangeRate>> getLatestRates(
      CountryCode base, List<CountryCode> quotes) {
    try {
      var quoteCodes = quotes.stream().map(CountryCode::currencyCode).toList();
      var dtos = dataSource.getLatestRates(base.currencyCode(), quoteCodes);
      return Either.right(dtos.stream().map(RateDto::toDomain).toList());
    } catch (IOException e) {
      return Either.left(new Failure.NetworkError(e.getMessage()));
    }
  }

  @Override
  public Either<Failure, List<ExchangeRate>> getRatesForDate(
      CountryCode base, List<CountryCode> quotes, LocalDate date) {
    try {
      var quoteCodes = quotes.stream().map(CountryCode::currencyCode).toList();
      var dtos = dataSource.getRatesForDate(base.currencyCode(), quoteCodes, date);
      return Either.right(dtos.stream().map(RateDto::toDomain).toList());
    } catch (IOException e) {
      return Either.left(new Failure.NetworkError(e.getMessage()));
    }
  }

  @Override
  public Either<Failure, List<ExchangeRate>> getRatesForDateRange(
      CountryCode base, List<CountryCode> quotes, LocalDate from, LocalDate to) {
    try {
      var quoteCodes = quotes.stream().map(CountryCode::currencyCode).toList();
      var dtos = dataSource.getRatesForDateRange(base.currencyCode(), quoteCodes, from, to);
      return Either.right(dtos.stream().map(RateDto::toDomain).toList());
    } catch (IOException e) {
      return Either.left(new Failure.NetworkError(e.getMessage()));
    }
  }
}
