package service;

import Utils.GlobalHottestDay;
import model.City;
import model.WeatherRecord;
import repository.CityRepository;
import strategy.WeatherMetricStrategy;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class AnalyticsService {

    private final CityRepository cityRepository;

    public AnalyticsService(CityRepository cityRepository) {
        this.cityRepository = cityRepository;
    }

    public OptionalDouble calculateMeanMaxTemp(List<WeatherRecord> records) {
        return records.stream()
                .mapToDouble(WeatherRecord::getMaxTemperature)
                .average();
    }

    public OptionalDouble calculateMeanMinTemp(List<WeatherRecord> records) {
        return records.stream().mapToDouble(WeatherRecord::getMinTemperature)
                .average();
    }

    public OptionalDouble calculateMaxTemp(List<WeatherRecord> records) {
        return records.stream().mapToDouble(WeatherRecord::getMaxTemperature).max();
    }

    public OptionalDouble calculateMinTemp(List<WeatherRecord> records) {
        return records.stream().mapToDouble(WeatherRecord::getMinTemperature).min();
    }

    public OptionalDouble calculatePrecipitationSum(List<WeatherRecord> records) {
        return records.stream()
                .mapToDouble(WeatherRecord::getPrecipitationSum)
                .reduce(Double::sum);
    }

    public OptionalDouble calculateWindSpeedMax(List<WeatherRecord> records) {
        return records.stream().mapToDouble(WeatherRecord::getMaxWindSpeed).max();
    }

    public static final Predicate<WeatherRecord> IS_HOT_DAY =
            r -> r.getMaxTemperature() >= 30.0;

    public static final Predicate<WeatherRecord> IS_COLD_DAY =
            r -> r.getMinTemperature() < 5.0;

    public static final Predicate<WeatherRecord> IS_RAINY_DAY =
            r -> r.getPrecipitationSum() >= 10.0;

    private long countDays(List<WeatherRecord> records, Predicate<WeatherRecord> predicate) {
        return records.stream()
                .filter(predicate)
                .count();
    }

    public long calculateNumOfHotDays(List<WeatherRecord> records) {
        return countDays(records, IS_HOT_DAY);
    }

    public long calculateNumOfColdDays(List<WeatherRecord> records) {
        return countDays(records, IS_COLD_DAY);
    }

    public long calculateNumOfRainyDays(List<WeatherRecord> records) {
        return countDays(records, IS_RAINY_DAY);
    }

    public Map<Boolean, Long> categorizeDays(List<WeatherRecord> records, Predicate<WeatherRecord> criteria) {
        return records.stream()
                .collect(Collectors.partitioningBy(criteria, Collectors.counting()));
    }

    public Map<YearMonth, List<WeatherRecord>> groupByMonth(List<WeatherRecord> records) {
        return records.stream()
                .collect(Collectors.groupingBy(
                        record -> YearMonth.from(record.getDate()),
                        TreeMap::new,
                        Collectors.toList()
                ));
    }

    // Ορισμός των Comparators
    private static final Comparator<WeatherRecord> BY_MAX_TEMP_DESC =
            Comparator.comparingDouble(WeatherRecord::getMaxTemperature).reversed();

    private static final Comparator<WeatherRecord> BY_MIN_TEMP_ASC =
            Comparator.comparingDouble(WeatherRecord::getMinTemperature);

    private static final Comparator<WeatherRecord> BY_PRECIPITATION_DESC =
            Comparator.comparingDouble(WeatherRecord::getPrecipitationSum).reversed();

    public Map<String, String> getHottestDays(List<WeatherRecord> records, int limit) {
        Locale greekLocale = Locale.forLanguageTag("el-GR");
        DateTimeFormatter greekDateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", greekLocale);
        return records.stream()
                .sorted(BY_MAX_TEMP_DESC)
                .limit(limit)
                .collect(Collectors.toMap(
                        r -> r.getDate().format(greekDateFormatter),
                        r -> String.format("%.1f °C", r.getMaxTemperature()),
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));
    }

    public Map<String, String> getColdestDays(List<WeatherRecord> records, int limit) {
        Locale greekLocale = Locale.forLanguageTag("el-GR");
        DateTimeFormatter greekDateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", greekLocale);
        return records.stream()
                .sorted(BY_MIN_TEMP_ASC)
                .limit(limit)
                .collect(Collectors.toMap(
                        r -> r.getDate().format(greekDateFormatter),
                        r -> String.format("%.1f °C", r.getMinTemperature()),
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));
    }

    public Map<String, String> getRainiestDays(List<WeatherRecord> records, int limit) {
        Locale greekLocale = Locale.forLanguageTag("el-GR");
        DateTimeFormatter greekDateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", greekLocale);
        return records.stream()
                .sorted(BY_PRECIPITATION_DESC)
                .limit(limit)
                .collect(Collectors.toMap(
                        r -> r.getDate().format(greekDateFormatter),
                        r -> String.format("%.1f mm", r.getPrecipitationSum()),
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));
    }

    public Map<String, Double> compareCities(
            List<WeatherRecord> allRecords,
            WeatherMetricStrategy strategy,
            boolean descending) {

        var valueComparator = Map.Entry.<String, Double>comparingByValue();
        if (descending) {
            valueComparator = valueComparator.reversed();
        }

        var recordsByCityId = allRecords.stream()
                .collect(Collectors.groupingBy(WeatherRecord::getCity_id));

        return recordsByCityId.entrySet().stream()
                .map(entry -> {
                    City city = cityRepository.findById(entry.getKey());
                    String cityName = (city != null) ? city.getName() : "Άγνωστη (" + entry.getKey() + ")";
                    double value = strategy.calculate(entry.getValue());
                    return Map.entry(cityName, value);
                })
                .filter(entry -> !Double.isNaN(entry.getValue()))
                .sorted(valueComparator)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    public List<GlobalHottestDay> getGlobalHottestDays(
            Map<City, List<WeatherRecord>> recordsByCity,
            int limit) {
        Locale greekLocale = Locale.forLanguageTag("el-GR");
        DateTimeFormatter greekDateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", greekLocale);
        return recordsByCity.entrySet().stream()
                .flatMap(entry -> entry.getValue().stream()
                        .map(r -> new GlobalHottestDay(
                                entry.getKey().getName(),
                                r.getDate().format(greekDateFormatter),
                                r.getMaxTemperature()
                        )))
                .sorted(Comparator.comparingDouble(GlobalHottestDay::value).reversed())
                .limit(limit)
                .toList();
    }
}
