package com.nxconsult.forecastjava;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ForecastsController {
    @GetMapping("/forecasts/{zipCode}")
    Forecast show(@PathVariable String zipCode) {
        return new Forecast(zipCode, 70., 65., 75.);
    }
}
