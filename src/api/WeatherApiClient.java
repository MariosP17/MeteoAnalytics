package api;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import model.City;
import model.WeatherRecord;
import service.WeatherService;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.*;

public class WeatherApiClient {

    private final HttpClient httpClient;

    private final WeatherService weatherService;

    private static final List<String> DEFAULT_METRICS = List.of(
            "temperature_2m_max",
            "temperature_2m_min",
            "precipitation_sum",
            "wind_speed_10m_max"
    );

    private enum WeatherMetric {
        TEMP_MAX("temperature_2m_max"),
        TEMP_MIN("temperature_2m_min"),
        PRECIPITATION("precipitation_sum"),
        WIND_SPEED("wind_speed_10m_max");

        private final String apiName;

        WeatherMetric(String apiName) {
            this.apiName = apiName;
        }

        public String getApiName() {
            return apiName;
        }

        @Override
        public String toString() {
            return apiName;
        }
    }

    public WeatherApiClient(WeatherService weatherService) {
        this.httpClient = HttpClient.newHttpClient();
        this.weatherService = weatherService;
    }

    public void fetchAndSaveWeather(City city, String startDate, String  endDate) {
        fetchAndSaveWeather(city, startDate, endDate, DEFAULT_METRICS);
    }

    public void fetchAndSaveWeather(City city, String startDate, String endDate, List<String> metrics) {
        String dailyParams = String.join(",", metrics);

        String url = String.format(
                Locale.US,
                "https://archive-api.open-meteo.com/v1/archive?latitude=%f&longitude=%f&start_date=%s&end_date=%s&daily=%s&timezone=Europe%%2FAthens",
                city.getLatitude(),
                city.getLongitude(),
                startDate,
                endDate,
                dailyParams
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new RuntimeException("Σφάλμα API (HTTP " + response.statusCode() + ")");
            }

            String Body = response.body();
            saveWeather(Body,city.getId());

        } catch (Exception e) {
            throw new RuntimeException("Αποτυχία επικοινωνίας με το Open-Meteo API: " + e.getMessage(), e);
        }
    }

    private void saveWeather(String Body, int cityId) {
        Gson gson = new Gson();
        JsonObject jsonBody =  gson.fromJson(Body, JsonObject.class);
        JsonObject daily = jsonBody.getAsJsonObject("daily");
        List<String> times = daily.getAsJsonArray("time").asList().stream().map(JsonElement::getAsString).toList();
        if  (times.isEmpty()) {
            throw new RuntimeException("Δεν υπάρχουν δεδομένα");
        }
        List<WeatherRecord> values = createWeatherRecords(times,daily,cityId);
        weatherService.addWeatherRecords(values);

    }

    private Double getNullableDouble(JsonObject daily, String metric, int i) {
        JsonArray values = daily.getAsJsonArray(metric);
        if (values == null || i >= values.size() || values.get(i).isJsonNull()) {
            return null;
        }
        return values.get(i).getAsDouble();
    }

    private List<WeatherRecord> createWeatherRecords(List<String> times, JsonObject daily, int cityId) {
        List<WeatherRecord> weatherRecords = new ArrayList<>();
        for(int i = 0; i < times.size(); i++) {
            weatherRecords.add(new WeatherRecord(
                    cityId,
                    LocalDate.parse(times.get(i)),
                    getNullableDouble(daily, WeatherMetric.TEMP_MAX.getApiName(), i),
                    getNullableDouble(daily, WeatherMetric.TEMP_MIN.getApiName(), i),
                    getNullableDouble(daily, WeatherMetric.PRECIPITATION.getApiName(), i),
                    getNullableDouble(daily, WeatherMetric.WIND_SPEED.getApiName(), i))
            );
        }
        return weatherRecords;
    }
}