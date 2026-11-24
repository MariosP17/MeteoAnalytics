package repository;

import model.City;
import java.util.List;

public interface CityRepository {
    List<City> findAll();
    City findById(int id);
}