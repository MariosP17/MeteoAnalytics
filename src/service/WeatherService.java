package service;

import model.City;
import model.WeatherRecord;
import repository.CityRepository;
import repository.WeatherRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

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


    public List<WeatherRecord> getWeatherRecords() { return weatherRepository.findAll();}

    public List<WeatherRecord> getWeatherRecordsInTimePeriod(City city, String startDate, String endDate) {
        return  weatherRepository.findByCityAndDateBetween(city.getId(),startDate,endDate);
    }

    public List<WeatherRecord> getWeatherRecordsInYear(City city, String year) {
        return   weatherRepository.findByCityAndYear(city.getId(),year);
    }

    public List<WeatherRecord> getWeatherRecordsInCity(City city) {
        return weatherRepository.findByCity(city.getId());
    }

    public void addWeatherRecords(List<WeatherRecord> weatherRecords) {
        weatherRepository.addWeatherRecords(weatherRecords);    }

    public Map<City, List<WeatherRecord>> getWeatherRecordsByCity() {
        var recordsById = weatherRepository.findAll().stream()
                .collect(Collectors.groupingBy(WeatherRecord::getCity_id));

        Map<City, List<WeatherRecord>> result = new TreeMap<>(Comparator.comparing(City::getName));
        recordsById.forEach((cityId, records) -> {
            City city = cityRepository.findById(cityId);
            if (city != null) {
                result.put(city, records);
            }
        });

        return result;
    }

    public Integer[] getYearsInDatabase(){
        return weatherRepository.getAvailableYears();
    }
}
