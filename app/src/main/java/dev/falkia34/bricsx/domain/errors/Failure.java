package dev.falkia34.bricsx.domain.errors;

public sealed interface Failure {
  record NetworkError(String message) implements Failure {}

  record InvalidCountry(String code) implements Failure {}

  record ApiError(int status, String message) implements Failure {}

  record ParseError(String message) implements Failure {}

  record InvalidDateRange(String message) implements Failure {}
}
