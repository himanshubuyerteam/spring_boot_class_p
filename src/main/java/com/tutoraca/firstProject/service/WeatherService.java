package com.tutoraca.firstProject.service;

import com.tutoraca.firstProject.model.WeatherApiResponse;
import com.tutoraca.firstProject.model.WeatherResponse;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class WeatherService {

    private static final Logger log = LoggerFactory.getLogger(WeatherService.class);

    private final RestTemplate restTemplate;
    private final RedisService redisService;
    private final String weatherApiBaseUrl;
    private final long cacheTtlSeconds;

    public WeatherService(
            @Value("${weather.api.base-url}") String weatherApiBaseUrl,
            @Value("${weather.cache.ttl-seconds}") long cacheTtlSeconds,
            RestTemplate restTemplate,
            RedisService redisService
    ) {
        this.weatherApiBaseUrl = weatherApiBaseUrl;
        this.restTemplate = restTemplate;
        this.redisService = redisService;
        this.cacheTtlSeconds = cacheTtlSeconds;
    }

    public WeatherResponse getCurrentWeatherFromApi(String city, double latitude, double longitude) {
        log.info("V1_API_CALL city={} lat={} lon={}", city, latitude, longitude);
        WeatherResponse response = fetchFromWeatherApi(city, latitude, longitude);
        log.info("V1_API_RESPONSE city={} temperatureC={} observedAt={}",
                city, response.getTemperatureCelsius(), response.getObservationTime());
        return response;
    }

    public WeatherResponse getCurrentWeatherWithCache(String city, double latitude, double longitude) {
        String cacheKey = buildCacheKey(city, latitude, longitude);
        WeatherResponse cachedResponse = redisService.getObject(cacheKey, WeatherResponse.class);

        if (cachedResponse != null) {
            Long ttlSeconds = redisService.getExpire(cacheKey);
            log.info("CACHE_HIT key={} ttlRemainingSeconds={}", cacheKey, ttlSeconds);
            cachedResponse.setSource("redis");
            return cachedResponse;
        }

        log.info("CACHE_MISS key={}", cacheKey);
        WeatherResponse response = fetchFromWeatherApi(city, latitude, longitude);

        redisService.saveObject(
                cacheKey,
                response,
                cacheTtlSeconds,
                TimeUnit.SECONDS
        );

        log.info("CACHE_WRITE key={} ttlSeconds={} source=api",
                cacheKey, cacheTtlSeconds);
        return response;
    }

    private WeatherResponse fetchFromWeatherApi(String city, double latitude, double longitude) {
        String url = UriComponentsBuilder.fromUriString(weatherApiBaseUrl)
                .path("/forecast")
                .queryParam("latitude", latitude)
                .queryParam("longitude", longitude)
//                .queryParam("current", "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m")
                .queryParam("timezone", "auto")
                .toUriString();

        log.info("API_URL {}", url);

        WeatherApiResponse apiResponse = restTemplate.getForObject(url, WeatherApiResponse.class);

        if (apiResponse == null || apiResponse.getCurrent() == null) {
            throw new IllegalStateException("Weather API returned an empty current weather response");
        }

        return new WeatherResponse(
                city,
                apiResponse.getLatitude(),
                apiResponse.getLongitude(),
                apiResponse.getTimezone(),
                apiResponse.getCurrent().getTime(),
                apiResponse.getCurrent().getTemperature(),
                apiResponse.getCurrent().getWindSpeed(),
                apiResponse.getCurrent().getHumidity(),
                apiResponse.getCurrent().getWeatherCode(),
                "api"
        );
    }

    private String buildCacheKey(String city, double latitude, double longitude) {
        return "weather:%s:%s:%s".formatted(
                city.trim().toLowerCase().replace(" ", "-"),
                latitude,
                longitude
        );
    }
}
