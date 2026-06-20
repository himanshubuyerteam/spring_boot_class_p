package com.tutoraca.firstProject.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class WeatherApiCurrent {

    private String time;
    @JsonProperty("interval")
    private int intervalSeconds;
    @JsonProperty("temperature_2m")
    private double temperature;
    @JsonProperty("wind_speed_10m")
    private double windSpeed;
    @JsonProperty("relative_humidity_2m")
    private int humidity;
    @JsonProperty("weather_code")
    private int weatherCode;

    public WeatherApiCurrent() {
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public int getIntervalSeconds() {
        return intervalSeconds;
    }

    public void setIntervalSeconds(int intervalSeconds) {
        this.intervalSeconds = intervalSeconds;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(double windSpeed) {
        this.windSpeed = windSpeed;
    }

    public int getHumidity() {
        return humidity;
    }

    public void setHumidity(int humidity) {
        this.humidity = humidity;
    }

    public int getWeatherCode() {
        return weatherCode;
    }

    public void setWeatherCode(int weatherCode) {
        this.weatherCode = weatherCode;
    }
}
