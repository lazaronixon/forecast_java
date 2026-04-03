package com.nxconsult.forecastjava;

public record Forecast(String zipCode, Double temperature, Double minTemperature, Double maxTemperature) { }
