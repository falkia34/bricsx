package dev.falkia34.bricsx.di;

import com.fasterxml.jackson.databind.ObjectMapper;
import dagger.Module;
import dagger.Provides;
import dev.falkia34.bricsx.infrastructure.datasources.FrankfurterDataSource;
import java.net.http.HttpClient;
import javax.inject.Singleton;

@Module
public class DataSourceModule {
  @Provides
  @Singleton
  public static FrankfurterDataSource provideFrankfurterDataSource(
      HttpClient httpClient, ObjectMapper mapper) {
    return new FrankfurterDataSource(httpClient, mapper);
  }
}
