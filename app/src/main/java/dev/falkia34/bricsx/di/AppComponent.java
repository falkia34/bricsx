package dev.falkia34.bricsx.di;

import dagger.Component;
import dev.falkia34.bricsx.application.GetExchangeRatesUseCase;
import javax.inject.Singleton;

@Singleton
@Component(modules = {AppModule.class, DataSourceModule.class, RepositoryModule.class})
public interface AppComponent {
  GetExchangeRatesUseCase getExchangeRatesUseCase();
}
