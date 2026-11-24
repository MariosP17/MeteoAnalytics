package repository;

import model.WeatherRecord;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class JdbcWeatherRepository implements WeatherRepository{

    public void addWeatherRecords(List<WeatherRecord> weatherRecords) {
        String sql = """
        INSERT OR IGNORE INTO DAILY_WEATHER\s
        (city_id, observation_date, temperature_max, temperature_min, precipitation_sum, wind_speed_max)\s
        VALUES (?, ?, ?, ?, ?, ?)
       \s""";

        try (Connection conn = DBHandler.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (WeatherRecord record : weatherRecords) {
                stmt.setInt(1, record.getCity_id());
                stmt.setString(2, record.getDate().toString());

                setNullableDouble(stmt, 3, record.getMaxTemperature());
                setNullableDouble(stmt, 4, record.getMinTemperature());
                setNullableDouble(stmt, 5, record.getPrecipitationSum());
                setNullableDouble(stmt, 6, record.getMaxWindSpeed());

                stmt.addBatch();
            }

            stmt.executeBatch();

        } catch (SQLException e) {
            throw new RuntimeException("Σφάλμα κατά την αποθήκευση των μετεωρολογικών εγγραφών", e);
        }
    }

    public List<WeatherRecord> findAll(){
        List<WeatherRecord> records = new ArrayList<>();
        String sql = """
        SELECT Id, City_Id, Observation_Date, Temperature_Max, Temperature_Min, Precipitation_Sum, Wind_Speed_Max FROM DAILY_WEATHER
        """;

        try (Connection conn = DBHandler.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                WeatherRecord record = new WeatherRecord(
                        rs.getInt("Id"),
                        rs.getInt("City_Id"),
                        LocalDate.parse(rs.getString("Observation_Date")),
                        rs.getDouble("Temperature_Max"),
                        rs.getDouble("Temperature_Min"),
                        rs.getDouble("Precipitation_Sum"),
                        rs.getDouble("Wind_Speed_Max")
                );
                records.add(record);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Σφάλμα κατά την ανάκτηση των μετερωλωγικών δεδομένων", e);
        }
        return records;
    }

    public List<WeatherRecord> findByCityAndDateBetween(int cityId, String  startDate, String  endDate) {
        List<WeatherRecord> records = new ArrayList<>();
        String sql = """
        SELECT Id, City_Id, Observation_Date, Temperature_Max, Temperature_Min, Precipitation_Sum, Wind_Speed_Max FROM DAILY_WEATHER
        WHERE City_Id = ? AND Observation_Date BETWEEN ? AND ?
        """;

        try (Connection conn = DBHandler.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
                 stmt.setInt(1,cityId);
                 stmt.setString(2,startDate);
                 stmt.setString(3,endDate);
            populateList(records, stmt);
        } catch (SQLException e) {
            throw new RuntimeException("Σφάλμα κατά την ανάκτηση των μετερωλωγικών δεδομένων σε συγκεκιμένο εύρος ημερομηνιών", e);
        }
        return records;
    }

    public List<WeatherRecord> findByCityAndYear(int cityId, String year) {
        List<WeatherRecord> records = new ArrayList<>();
        String sql = """
        SELECT Id, City_Id, Observation_Date, Temperature_Max, Temperature_Min, Precipitation_Sum, Wind_Speed_Max FROM DAILY_WEATHER
        WHERE City_Id = ? AND Observation_Date BETWEEN ? AND ?
        """;

        try (Connection conn = DBHandler.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1,cityId);
            stmt.setString(2,year+"-01-01");
            stmt.setString(3,year+"-12-31");
            populateList(records, stmt);
        } catch (SQLException e) {
            throw new RuntimeException("Σφάλμα κατά την ανάκτηση των μετερωλωγικών δεδομένων σε συγκεκιμένο εύρος ημερομηνιών", e);
        }
        return records;
    }

    public List<WeatherRecord> findByCity(int cityId) {
        List<WeatherRecord> records = new ArrayList<>();
        String sql = """
        SELECT Id, City_Id, Observation_Date, Temperature_Max, Temperature_Min, Precipitation_Sum, Wind_Speed_Max FROM DAILY_WEATHER
        WHERE City_Id = ?
        """;

        try (Connection conn = DBHandler.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1,cityId);
            populateList(records, stmt);
        } catch (SQLException e) {
            throw new RuntimeException("Σφάλμα κατά την ανάκτηση των μετερωλωγικών δεδομένων σε συγκεκιμένο εύρος ημερομηνιών", e);
        }
        return records;
    }

    private void populateList(List<WeatherRecord> records, PreparedStatement stmt) throws SQLException {
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                WeatherRecord record = new WeatherRecord(
                        rs.getInt("Id"),
                        rs.getInt("City_Id"),
                        LocalDate.parse(rs.getString("Observation_Date")),
                        rs.getDouble("Temperature_Max"),
                        rs.getDouble("Temperature_Min"),
                        rs.getDouble("Precipitation_Sum"),
                        rs.getDouble("Wind_Speed_Max")
                );
                records.add(record);
            }
        }
    }

    public Integer[] getAvailableYears(){
        Set<Integer> years = new HashSet<>();
        String sql = """
        SELECT DISTINCT Observation_Date FROM DAILY_WEATHER
        """;

        try (Connection conn = DBHandler.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                years.add(LocalDate.parse(rs.getString("Observation_Date")).getYear());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Σφάλμα κατά την ανάκτηση των μετερωλωγικών δεδομένων", e);
        }
        return years.toArray(new Integer[0]);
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
