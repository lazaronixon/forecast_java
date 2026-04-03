package com.nxconsult.forecastjava;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;

import java.util.concurrent.TimeUnit;

@SpringBootApplication
@EnableCaching
public class ForecastJavaApplication {

	public static void main(String[] args) {
		SpringApplication.run(ForecastJavaApplication.class, args);
	}

	@Bean
	public CacheManager shortLivedCacheManager() {
		CaffeineCacheManager cacheManager = new CaffeineCacheManager();
		cacheManager.setCaffeine(Caffeine.newBuilder().expireAfterWrite(15, TimeUnit.MINUTES));
		return cacheManager;
	}
}
