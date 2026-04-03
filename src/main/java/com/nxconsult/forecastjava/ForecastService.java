package com.nxconsult.forecastjava;

import io.github.mbenincasa.javaopenweathermapclient.client.DefaultOpenWeatherMapClient;
import io.github.mbenincasa.javaopenweathermapclient.client.OpenWeatherMapClient;
import io.github.mbenincasa.javaopenweathermapclient.dto.response.CurrentWeatherDTO;
import io.github.mbenincasa.javarestclient.exception.RestClientException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class ForecastService {
    @Value("${app.openWeatherApiKey}")
    private String openWeatherApiKey;

    @Cacheable(value = "forecasts", cacheManager = "shortLivedCacheManager")
    public CurrentWeatherDTO fetchCurrentWeather(String zipCode) throws RestClientException {
        return openWeatherClient().currentWeather().zipCode(zipCode, "us").response();
    }

    private OpenWeatherMapClient openWeatherClient() {
        return new DefaultOpenWeatherMapClient(openWeatherApiKey);
    }
}
