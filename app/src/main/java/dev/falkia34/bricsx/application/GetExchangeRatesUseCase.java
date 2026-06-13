package dev.falkia34.bricsx.application;

import dev.falkia34.bricsx.domain.entities.CountryCode;
import dev.falkia34.bricsx.domain.entities.ExchangeRate;
import dev.falkia34.bricsx.domain.entities.Pair;
import dev.falkia34.bricsx.domain.errors.Failure;
import dev.falkia34.bricsx.domain.repositories.ExchangeRateRepository;
import io.vavr.control.Either;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class GetExchangeRatesUseCase {
  private final ExchangeRateRepository repository;

  @Inject
  public GetExchangeRatesUseCase(ExchangeRateRepository repository) {
    this.repository = repository;
  }

  public Either<Failure, List<ExchangeRate>> execute(List<Pair<CountryCode, CountryCode>> pairs) {
    var allRates = new ArrayList<ExchangeRate>();
    for (var pair : pairs) {
      var result = repository.getLatestRates(pair.first(), List.of(pair.second()));
      if (result.isLeft()) {
        return Either.left(result.getLeft());
      }
      allRates.addAll(result.get());
    }
    return Either.right(allRates);
  }

  public Either<Failure, List<ExchangeRate>> execute(
      List<Pair<CountryCode, CountryCode>> pairs, LocalDate date) {
    var allRates = new ArrayList<ExchangeRate>();
    for (var pair : pairs) {
      var result = repository.getRatesForDate(pair.first(), List.of(pair.second()), date);
      if (result.isLeft()) {
        return Either.left(result.getLeft());
      }
      allRates.addAll(result.get());
    }
    return Either.right(allRates);
  }

  public Either<Failure, List<ExchangeRate>> execute(
      List<Pair<CountryCode, CountryCode>> pairs, LocalDate from, LocalDate to) {
    var allRates = new ArrayList<ExchangeRate>();
    for (var pair : pairs) {
      var result = repository.getRatesForDateRange(pair.first(), List.of(pair.second()), from, to);
      if (result.isLeft()) {
        return Either.left(result.getLeft());
      }
      allRates.addAll(result.get());
    }
    return Either.right(allRates);
  }
}
