package com.nxconsult.forecastjava;

import io.github.mbenincasa.javaopenweathermapclient.client.DefaultOpenWeatherMapClient;
import io.github.mbenincasa.javaopenweathermapclient.client.OpenWeatherMapClient;
import io.github.mbenincasa.javaopenweathermapclient.dto.response.CurrentWeatherDTO;
import io.github.mbenincasa.javaopenweathermapclient.exception.OpenWeatherMapException;
import io.github.mbenincasa.javarestclient.exception.RestClientException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class ForecastsController {
    @Value("${app.openWeatherApiKey}")
    private String openWeatherApiKey;

    @GetMapping("/forecasts/{zipCode}")
    @Cacheable(value = "forecasts", cacheManager = "shortLivedCacheManager")
    public Forecast show(@PathVariable String zipCode) throws RestClientException {
        return buildForecastFrom(fetchCurrentWeather(zipCode));
    }

    @ExceptionHandler(OpenWeatherMapException.class)
    private ResponseEntity<Void> OpenWeatherMapExceptionHandler(OpenWeatherMapException ex) {
        return ResponseEntity.notFound().build();
    }

    private Forecast buildForecastFrom(CurrentWeatherDTO weather) {
        return new Forecast(weather.getMain().getTemp(), weather.getMain().getTempMin(), weather.getMain().getTempMax());
    }

    private CurrentWeatherDTO fetchCurrentWeather(String zipCode) throws RestClientException {
        return openWeatherClient().currentWeather().zipCode(zipCode, "us").response();
    }

    private OpenWeatherMapClient openWeatherClient() {
        return new DefaultOpenWeatherMapClient(openWeatherApiKey);
    }
}
