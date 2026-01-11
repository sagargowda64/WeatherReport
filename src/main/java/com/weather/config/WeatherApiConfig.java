package com.weather.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WeatherApiConfig {

    @Value("${weather.api.url}")
    private String weatherApiUrl;

    @Value("${weather.api.timeout:5000}")
    private int timeout;

    @Bean
    public WebClient weatherApiClient() {
        return WebClient.builder()
                .baseUrl(weatherApiUrl)
                .build();
    }
}
