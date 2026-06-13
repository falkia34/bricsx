package dev.falkia34.bricsx.utils;

import dev.falkia34.bricsx.domain.entities.CountryCode;
import dev.falkia34.bricsx.domain.entities.Pair;
import java.util.ArrayList;
import java.util.List;

public final class PairGenerator {
  private PairGenerator() {}

  public static List<Pair<CountryCode, CountryCode>> generate(List<CountryCode> countries) {
    var pairs = new ArrayList<Pair<CountryCode, CountryCode>>();
    for (int i = 0; i < countries.size(); i++) {
      for (int j = 0; j < countries.size(); j++) {
        if (i != j) {
          pairs.add(new Pair<>(countries.get(i), countries.get(j)));
        }
      }
    }
    return pairs;
  }
}
