package com.supermarket.monitor.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;
import java.util.Random;

@Slf4j
@Service
public class WeatherService {

    private final Random random = new Random();
    private String currentWeather = "rainy";
    private boolean isPlumRainSeason = true;
    private long lastUpdateTime = 0;

    public String getCurrentWeather() {
        updateWeatherIfNeeded();
        return currentWeather;
    }

    public boolean isPlumRainSeason() {
        return isPlumRainSeason;
    }

    public boolean isRainyOrPlumSeason() {
        return "rainy".equals(getCurrentWeather()) || isPlumRainSeason();
    }

    private void updateWeatherIfNeeded() {
        long now = System.currentTimeMillis();
        if (now - lastUpdateTime < 120000) return;
        lastUpdateTime = now;

        String[] weathers = {"rainy", "rainy", "rainy", "cloudy"};
        currentWeather = weathers[random.nextInt(weathers.length)];
        isPlumRainSeason = random.nextDouble() < 0.7;
        log.info("Weather updated: {}, plumRainSeason: {}", currentWeather, isPlumRainSeason);
    }
}
