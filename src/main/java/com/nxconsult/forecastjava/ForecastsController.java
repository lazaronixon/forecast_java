package com.nxconsult.forecastjava;

import io.github.mbenincasa.javaopenweathermapclient.dto.response.CurrentWeatherDTO;
import io.github.mbenincasa.javaopenweathermapclient.exception.OpenWeatherMapException;
import io.github.mbenincasa.javarestclient.exception.RestClientException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class ForecastsController {
    @Autowired
    private ForecastService forecastService;

    @Autowired
    private CacheManager shortLivedCacheManager;

    @GetMapping("/forecasts/{zipCode}")
    public Forecast show(@PathVariable String zipCode, HttpServletResponse response) throws RestClientException {
        response.setHeader("X-Cache", isFromCache(zipCode) ? "HIT" : "MISS");
        return buildForecastFrom(forecastService.fetchCurrentWeather(zipCode));
    }

    @ExceptionHandler(OpenWeatherMapException.class)
    private ResponseEntity<Void> OpenWeatherMapExceptionHandler() {
        return ResponseEntity.notFound().build();
    }

    private Boolean isFromCache(String zipCode) {
        return shortLivedCacheManager.getCache("forecasts").get(zipCode) != null;
    }

    private Forecast buildForecastFrom(CurrentWeatherDTO weather) {
        return new Forecast(weather.getMain().getTemp(), weather.getMain().getTempMin(), weather.getMain().getTempMax());
    }
}
