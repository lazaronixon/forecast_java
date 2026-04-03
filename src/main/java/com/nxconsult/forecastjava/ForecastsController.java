package com.nxconsult.forecastjava;

import io.github.mbenincasa.javaopenweathermapclient.dto.response.CurrentWeatherDTO;
import io.github.mbenincasa.javaopenweathermapclient.exception.OpenWeatherMapException;
import io.github.mbenincasa.javarestclient.exception.RestClientException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class ForecastsController {
    @Autowired
    private ForecastService forecastService;

    @GetMapping("/forecasts/{zipCode}")
    public Forecast show(@PathVariable String zipCode) throws RestClientException {
        return buildForecastFrom(forecastService.fetchCurrentWeather(zipCode));
    }

    @ExceptionHandler(OpenWeatherMapException.class)
    private ResponseEntity<Void> OpenWeatherMapExceptionHandler() {
        return ResponseEntity.notFound().build();
    }

    private Forecast buildForecastFrom(CurrentWeatherDTO weather) {
        return new Forecast(weather.getMain().getTemp(), weather.getMain().getTempMin(), weather.getMain().getTempMax());
    }
}
