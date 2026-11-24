package repository;

import model.WeatherRecord;

import java.util.List;

public interface WeatherRepository {

    List<WeatherRecord> findAll();

    List<WeatherRecord> findByCityAndYear(int cityId, String year);

    List<WeatherRecord> findByCityAndDateBetween(int cityId, String  startDate, String  endDate);

    List<WeatherRecord> findByCity(int cityId);

    void addWeatherRecords(List<WeatherRecord> weatherRecords);

    Integer[] getAvailableYears();
}
