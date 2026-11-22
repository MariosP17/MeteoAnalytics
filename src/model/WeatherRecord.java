package model;

import java.time.LocalDate;
import java.time.ZonedDateTime;

public class WeatherRecord {
    private int id;
    private int city_id;
    private LocalDate date;
    private double maxTemperature;
    private double minTemperature;
    private double precipitationSum;
    private double maxWindSpeed;

    public WeatherRecord(int id, int city_id, LocalDate date, double maxTemperature, double minTemperature, double precipitationSum, double maxWindSpeed) {
        this.id = id;
        this.city_id = city_id;
        this.date = date;
        this.maxTemperature = maxTemperature;
        this.minTemperature = minTemperature;
        this.precipitationSum = precipitationSum;
        this.maxWindSpeed = maxWindSpeed;
        this.precipitationSum = precipitationSum;
    }

    public WeatherRecord(int city_id, LocalDate date, double maxTemperature, double minTemperature, double precipitationSum, double maxWindSpeed) {
        this.city_id = city_id;
        this.date = date;
        this.maxTemperature = maxTemperature;
        this.minTemperature = minTemperature;
        this.precipitationSum = precipitationSum;
        this.maxWindSpeed = maxWindSpeed;
        this.precipitationSum = precipitationSum;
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
    public double getMaxTemperature() {
        return maxTemperature;
    }
    public void setMaxTemperature(double maxTemperature) {
        this.maxTemperature = maxTemperature;
    }
    public double getMinTemperature() {
        return minTemperature;
    }
    public void setMinTemperature(double minTemperature) {
        this.minTemperature = minTemperature;
    }
    public double getPrecipitationSum() {
        return precipitationSum;
    }
    public void setPrecipitationSum(double precipitationSum) {
        this.precipitationSum = precipitationSum;
    }
    public double getMaxWindSpeed() {
        return maxWindSpeed;
    }
    public void setMaxWindSpeed(double maxWindSpeed) {
        this.maxWindSpeed = maxWindSpeed;
    }

}


