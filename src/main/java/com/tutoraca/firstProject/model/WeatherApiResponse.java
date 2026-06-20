package com.tutoraca.firstProject.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class WeatherApiResponse {

    private double latitude;
    private double longitude;
    private String timezone;
    @JsonProperty("current")
    private WeatherApiCurrent current;

    public WeatherApiResponse() {
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public WeatherApiCurrent getCurrent() {
        return current;
    }

    public void setCurrent(WeatherApiCurrent current) {
        this.current = current;
    }
}
