package strategy;

import model.WeatherRecord;

import java.util.List;
import java.util.OptionalDouble;

public class MeanMaxTempStrategy implements WeatherMetricStrategy {
    @Override
    public double calculate(List<WeatherRecord> records) {
        return records.stream()
                .mapToDouble(WeatherRecord::getMaxTemperature)
                .average()
                .orElse(Double.NaN);
    }
}
