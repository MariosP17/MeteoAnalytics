package repository;

import model.WeatherRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;

public class JdbcWeatherRepository implements WeatherRepository{

    public void addWeatherRecords(List<WeatherRecord> weatherRecords) {
        // Αν χρησιμοποιείς SQLite: INSERT OR IGNORE INTO ...
        // Αν χρησιμοποιείς H2 (σε PostgreSQL mode) ή SQLite: ... ON CONFLICT(city_id, observation_date) DO NOTHING
        String sql = """
        INSERT OR IGNORE INTO DAILY_WEATHER 
        (city_id, observation_date, temperature_max, temperature_min, precipitation_sum, wind_speed_max) 
        VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DBHandler.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (WeatherRecord record : weatherRecords) {
                stmt.setInt(1, record.getCity_id());
                stmt.setString(2, record.getDate().toString());

                setNullableDouble(stmt, 3, record.getMaxTemperature());
                setNullableDouble(stmt, 4, record.getMinTemperature());
                setNullableDouble(stmt, 5, record.getPrecipitationSum());
                setNullableDouble(stmt, 6, record.getPrecipitationSum());

                stmt.addBatch();
            }

            stmt.executeBatch();

        } catch (SQLException e) {
            throw new RuntimeException("Σφάλμα κατά την αποθήκευση των μετεωρολογικών εγγραφών", e);
        }
    }

    // Βοηθητική μέθοδος ώστε τα null να μπαίνουν ως SQL NULL και όχι 0.0 (ή NullPointerException)
    private void setNullableDouble(PreparedStatement stmt, int index, Double value) throws SQLException {
        if (value == null) {
            stmt.setNull(index, Types.DOUBLE);
        } else {
            stmt.setDouble(index, value);
        }
    }
}
