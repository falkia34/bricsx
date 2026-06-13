package dev.falkia34.bricsx.di;

import dagger.Binds;
import dagger.Module;
import dev.falkia34.bricsx.domain.repositories.ExchangeRateRepository;
import dev.falkia34.bricsx.infrastructure.repositories.ExchangeRateRepositoryImpl;
import javax.inject.Singleton;

@Module
public abstract class RepositoryModule {
  @Binds
  @Singleton
  public abstract ExchangeRateRepository bindExchangeRateRepository(
      ExchangeRateRepositoryImpl impl);
}
