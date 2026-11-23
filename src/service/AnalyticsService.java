package service;

import model.City;
import model.WeatherRecord;
import repository.JdbcCityRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;

public class AnalyticsService {

    public OptionalDouble calculateMeanMaxTemp(List<WeatherRecord> records){
        return records.stream()
                .mapToDouble(WeatherRecord::getMaxTemperature)
                .average();
    }

    public OptionalDouble calculateMeanMinTemp(List<WeatherRecord> records){
        return records.stream().mapToDouble(WeatherRecord::getMinTemperature)
                .average();
    }

    public OptionalDouble calculateMaxTemp(List<WeatherRecord> records){
        return records.stream().mapToDouble(WeatherRecord::getMaxTemperature).max();
    }

    public OptionalDouble calculateMinTemp(List<WeatherRecord> records){
        return records.stream().mapToDouble(WeatherRecord::getMinTemperature).min();
    }

    public OptionalDouble calculatePrecipitationSum(List<WeatherRecord> records){
        return records.stream()
                .mapToDouble(WeatherRecord::getPrecipitationSum)
                .reduce(Double::sum);
    }

    public OptionalDouble calculateWindSpeedMax(List<WeatherRecord> records){
        return records.stream().mapToDouble(WeatherRecord::getMaxWindSpeed).max();
    }

    public long calculateNumOfHotDays(List<WeatherRecord> records){
        return records.stream().mapToDouble(WeatherRecord::getMaxTemperature).filter(val -> val >= 30.0).count();
    }

}
