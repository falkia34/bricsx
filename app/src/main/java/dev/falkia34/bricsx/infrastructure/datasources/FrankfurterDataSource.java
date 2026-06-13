package dev.falkia34.bricsx.infrastructure.datasources;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.falkia34.bricsx.infrastructure.dtos.RateDto;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class FrankfurterDataSource {
  private static final String BASE_URL = "https://api.frankfurter.dev/v2";
  private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

  private final HttpClient httpClient;
  private final ObjectMapper mapper;

  @Inject
  public FrankfurterDataSource(HttpClient httpClient, ObjectMapper mapper) {
    this.httpClient = httpClient;
    this.mapper = mapper;
  }

  public List<RateDto> getLatestRates(String base, List<String> quotes) throws IOException {
    var uri = URI.create(BASE_URL + "/rates?base=" + base + "&quotes=" + String.join(",", quotes));
    return fetch(uri);
  }

  public List<RateDto> getRatesForDate(String base, List<String> quotes, LocalDate date)
      throws IOException {
    var uri =
        URI.create(
            BASE_URL
                + "/rates?base="
                + base
                + "&quotes="
                + String.join(",", quotes)
                + "&date="
                + date.format(DATE_FMT));
    return fetch(uri);
  }

  public List<RateDto> getRatesForDateRange(
      String base, List<String> quotes, LocalDate from, LocalDate to) throws IOException {
    var uri =
        URI.create(
            BASE_URL
                + "/rates?base="
                + base
                + "&quotes="
                + String.join(",", quotes)
                + "&from="
                + from.format(DATE_FMT)
                + "&to="
                + to.format(DATE_FMT));
    return fetch(uri);
  }

  private List<RateDto> fetch(URI uri) throws IOException {
    var request = HttpRequest.newBuilder(uri).GET().build();
    try {
      var response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() >= 400) {
        throw new IOException("API returned HTTP " + response.statusCode());
      }
      return mapper.readValue(response.body(), new TypeReference<List<RateDto>>() {});
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IOException("Request interrupted", e);
    }
  }
}
