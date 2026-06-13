package dev.falkia34.bricsx.domain.entities;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExchangeRate(CountryCode base, CountryCode target, BigDecimal rate, LocalDate date) {}
