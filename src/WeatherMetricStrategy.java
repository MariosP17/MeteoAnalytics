import model.WeatherRecord;

import java.util.List;

@FunctionalInterface
public interface WeatherMetricStrategy {
    double calculate(List<WeatherRecord> records);
}