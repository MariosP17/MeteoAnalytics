package repository;

import model.City;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcCityRepository implements CityRepository {

    @Override
    public List<City> findAll() {
        List<City> cities = new ArrayList<>();
        String sql = "SELECT id, name, latitude, longitude FROM CITY";

        try (Connection conn = DBHandler.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                City city = new City(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("latitude"),
                        rs.getDouble("longitude")
                );
                cities.add(city);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Σφάλμα κατά την ανάκτηση των πόλεων", e);
        }
        return cities;
    }

    // Εδώ υλοποιείς αντίστοιχα τα findByName και save...
}