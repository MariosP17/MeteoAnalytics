package service;

import model.City;
import model.WeatherRecord;
import repository.CityRepository;
import repository.WeatherRepository;

import java.util.List;

public class WeatherService {

    private final CityRepository cityRepository;

    private final WeatherRepository weatherRepository;

    public  WeatherService(CityRepository cityRepository, WeatherRepository weatherRepository) {
        this.cityRepository = cityRepository;
        this.weatherRepository = weatherRepository;
    }

    public List<City> getCities() {
        return cityRepository.findAll();
    }

    public void addWeatherRecords(List<WeatherRecord> weatherRecords) {
        weatherRepository.addWeatherRecords(weatherRecords);    }
}
