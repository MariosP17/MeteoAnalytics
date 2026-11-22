package repository;

import model.WeatherRecord;

import java.util.List;

public interface WeatherRepository {

//    void addWeatherRecord(WeatherRecord weatherRecord);

    void addWeatherRecords(List<WeatherRecord> weatherRecords);
}
