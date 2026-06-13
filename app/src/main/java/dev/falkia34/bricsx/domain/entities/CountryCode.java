package dev.falkia34.bricsx.domain.entities;

import java.util.Arrays;

public enum CountryCode {
  BR("BRL", "Brazil", "Brazilian Real"),
  CN("CNY", "China", "Chinese Yuan"),
  ZA("ZAR", "South Africa", "South African Rand"),
  EG("EGP", "Egypt", "Egyptian Pound"),
  ET("ETB", "Ethiopia", "Ethiopian Birr"),
  IN("INR", "India", "Indian Rupee"),
  ID("IDR", "Indonesia", "Indonesian Rupiah"),
  IR("IRR", "Iran", "Iranian Rial"),
  RU("RUB", "Russia", "Russian Ruble"),
  AE("AED", "UAE", "UAE Dirham");

  private final String currencyCode;
  private final String countryName;
  private final String currencyName;

  CountryCode(String currencyCode, String countryName, String currencyName) {
    this.currencyCode = currencyCode;
    this.countryName = countryName;
    this.currencyName = currencyName;
  }

  public String currencyCode() {
    return currencyCode;
  }

  public String countryName() {
    return countryName;
  }

  public String currencyName() {
    return currencyName;
  }

  public static CountryCode fromAlpha2(String alpha2) {
    return Arrays.stream(values())
        .filter(c -> c.name().equalsIgnoreCase(alpha2))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown country code: " + alpha2));
  }

  public static CountryCode fromCurrencyCode(String currencyCode) {
    return Arrays.stream(values())
        .filter(c -> c.currencyCode.equalsIgnoreCase(currencyCode))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unknown currency code: " + currencyCode));
  }
}
