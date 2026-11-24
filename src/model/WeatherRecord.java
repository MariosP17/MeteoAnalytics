package model;

import java.time.LocalDate;

public class WeatherRecord {
    private int id;
    private int city_id;
    private LocalDate date;
    private Double maxTemperature;
    private Double minTemperature;
    private Double precipitationSum;
    private Double maxWindSpeed;

    public WeatherRecord(int id, int city_id, LocalDate date, Double maxTemperature, Double minTemperature, Double precipitationSum, Double maxWindSpeed) {
        this.id = id;
        this.city_id = city_id;
        this.date = date;
        this.maxTemperature = maxTemperature;
        this.minTemperature = minTemperature;
        this.precipitationSum = precipitationSum;
        this.maxWindSpeed = maxWindSpeed;
    }

    public WeatherRecord(int city_id, LocalDate date, Double maxTemperature, Double minTemperature, Double precipitationSum, Double maxWindSpeed) {
        this.city_id = city_id;
        this.date = date;
        this.maxTemperature = maxTemperature;
        this.minTemperature = minTemperature;
        this.precipitationSum = precipitationSum;
        this.maxWindSpeed = maxWindSpeed;
    }

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public int getCity_id() {
        return city_id;
    }
    public void setCity_id(int city_id) {
        this.city_id = city_id;
    }
    public LocalDate getDate() {
        return date;
    }
    public void setDate(LocalDate date) {
        this.date = date;
    }
    public Double getMaxTemperature() {
        return maxTemperature;
    }
    public void setMaxTemperature(Double maxTemperature) {
        this.maxTemperature = maxTemperature;
    }
    public Double getMinTemperature() {
        return minTemperature;
    }
    public void setMinTemperature(Double minTemperature) {
        this.minTemperature = minTemperature;
    }
    public Double getPrecipitationSum() {
        return precipitationSum;
    }
    public void setPrecipitationSum(Double precipitationSum) {
        this.precipitationSum = precipitationSum;
    }
    public Double getMaxWindSpeed() {
        return maxWindSpeed;
    }
    public void setMaxWindSpeed(Double maxWindSpeed) {
        this.maxWindSpeed = maxWindSpeed;
    }

}


