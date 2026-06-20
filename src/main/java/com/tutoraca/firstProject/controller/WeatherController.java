package com.tutoraca.firstProject.controller;

import com.tutoraca.firstProject.model.WeatherResponse;
import com.tutoraca.firstProject.service.WeatherService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/v1/current")
    public WeatherResponse getCurrentWeatherV1(
            @RequestParam(defaultValue = "Bengaluru") String city,
            @RequestParam(defaultValue = "12.9716") double lat,
            @RequestParam(defaultValue = "77.5946") double lon
    ) {
        return weatherService.getCurrentWeatherFromApi(city, lat, lon);
    }

    @GetMapping("/v2/current")
    public WeatherResponse getCurrentWeatherV2(
            @RequestParam(defaultValue = "Bengaluru") String city,
            @RequestParam(defaultValue = "12.9716") double lat,
            @RequestParam(defaultValue = "77.5946") double lon
    ) {
        return weatherService.getCurrentWeatherWithCache(city, lat, lon);
    }
}
