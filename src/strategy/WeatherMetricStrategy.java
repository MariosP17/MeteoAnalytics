package strategy;

import model.WeatherRecord;

import java.util.List;
import java.util.Map;

@FunctionalInterface
public interface WeatherMetricStrategy {
    double calculate(List<WeatherRecord> records);
}