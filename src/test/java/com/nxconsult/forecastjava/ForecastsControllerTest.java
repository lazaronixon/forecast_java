package com.nxconsult.forecastjava;

import io.github.mbenincasa.javaopenweathermapclient.dto.response.CurrentWeatherDTO;
import io.github.mbenincasa.javaopenweathermapclient.dto.response.common.Main;
import io.github.mbenincasa.javaopenweathermapclient.exception.OpenWeatherMapException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ForecastsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ForecastService forecastService;

    @Autowired
    private CacheManager shortLivedCacheManager;

    @BeforeEach
    void clearCache() {
        shortLivedCacheManager.getCache("forecasts").clear();
    }

    @Test
    void returnsForcastDataForValidZipCode() throws Exception {
        CurrentWeatherDTO weather = stubWeather(72.0, 65.0, 80.0);
        when(forecastService.fetchCurrentWeather("90210")).thenReturn(weather);

        mockMvc.perform(get("/forecasts/90210"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.temp").value(72.0))
                .andExpect(jsonPath("$.tempMin").value(65.0))
                .andExpect(jsonPath("$.tempMax").value(80.0));
    }

    @Test
    void returnsCacheMissOnFirstRequest() throws Exception {
        CurrentWeatherDTO weather = stubWeather(72.0, 65.0, 80.0);
        when(forecastService.fetchCurrentWeather("90210")).thenReturn(weather);

        mockMvc.perform(get("/forecasts/90210"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Cache", "MISS"));
    }

    @Test
    void returnsCacheHitOnSubsequentRequest() throws Exception {
        CurrentWeatherDTO weather = stubWeather(72.0, 65.0, 80.0);
        when(forecastService.fetchCurrentWeather("90210")).thenReturn(weather);
        shortLivedCacheManager.getCache("forecasts").put("90210", weather);

        mockMvc.perform(get("/forecasts/90210"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Cache", "HIT"));
    }

    @Test
    void returns404WhenOpenWeatherMapExceptionThrown() throws Exception {
        when(forecastService.fetchCurrentWeather("00000")).thenThrow(new OpenWeatherMapException("Not found"));

        mockMvc.perform(get("/forecasts/00000"))
                .andExpect(status().isNotFound());
    }

    private CurrentWeatherDTO stubWeather(Double temp, Double tempMin, Double tempMax) {
        Main main = new Main(temp, null, tempMin, tempMax, null, null, null, null, null);
        CurrentWeatherDTO weather = mock(CurrentWeatherDTO.class);
        when(weather.getMain()).thenReturn(main);
        return weather;
    }
}
