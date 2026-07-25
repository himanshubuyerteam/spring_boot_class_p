package com.tutoraca.firstProject.model;

public class WeatherResponse {

    private String city;
    private double latitude;
    private double longitude;
    private String timezone;
    private String observationTime;
    private double temperatureCelsius;
    private double windSpeedKmh;
    private int humidityPercent;
    private int weatherCode;
    private String source;

    public WeatherResponse() {
    }

    public WeatherResponse(
            String city,
            double latitude,
            double longitude,
            String timezone,
            String observationTime,
            double temperatureCelsius,
            double windSpeedKmh,
            int humidityPercent,
            int weatherCode,
            String source
    ) {
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
        this.timezone = timezone;
        this.observationTime = observationTime;
        this.temperatureCelsius = temperatureCelsius;
        this.windSpeedKmh = windSpeedKmh;
        this.humidityPercent = humidityPercent;
        this.weatherCode = weatherCode;
        this.source = source;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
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

    public String getObservationTime() {
        return observationTime;
    }

    public void setObservationTime(String observationTime) {
        this.observationTime = observationTime;
    }

    public double getTemperatureCelsius() {
        return temperatureCelsius;
    }

    public void setTemperatureCelsius(double temperatureCelsius) {
        this.temperatureCelsius = temperatureCelsius;
    }

    public double getWindSpeedKmh() {
        return windSpeedKmh;
    }

    public void setWindSpeedKmh(double windSpeedKmh) {
        this.windSpeedKmh = windSpeedKmh;
    }

    public int getHumidityPercent() {
        return humidityPercent;
    }

    public void setHumidityPercent(int humidityPercent) {
        this.humidityPercent = humidityPercent;
    }

    public int getWeatherCode() {
        return weatherCode;
    }

    public void setWeatherCode(int weatherCode) {
        this.weatherCode = weatherCode;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}
