package strategy;

import model.WeatherRecord;

import java.util.List;
import java.util.Objects;

public class MeanMaxTempStrategy implements WeatherMetricStrategy {
    @Override
    public double calculate(List<WeatherRecord> records) {
        return records.stream()
                .map(WeatherRecord::getMaxTemperature)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(Double.NaN);
    }
}
