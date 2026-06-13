package dev.falkia34.bricsx.domain.entities;

import java.util.List;

public record ExchangeRateSeries(CountryCode base, CountryCode target, List<ExchangeRate> rates) {}
