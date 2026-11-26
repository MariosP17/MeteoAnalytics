package service;

import Utils.GlobalHottestDay;
import model.City;
import model.WeatherRecord;
import repository.CityRepository;
import strategy.WeatherMetricStrategy;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.DoubleStream;

public class AnalyticsService {

    private final CityRepository cityRepository;

    public AnalyticsService(CityRepository cityRepository) {
        this.cityRepository = cityRepository;
    }

    private DoubleStream valuesOf(List<WeatherRecord> records, Function<WeatherRecord, Double> getter) {
        return records.stream()
                .map(getter)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue);
    }

    public OptionalDouble calculateMeanMaxTemp(List<WeatherRecord> records) {
        return valuesOf(records, WeatherRecord::getMaxTemperature).average();
    }

    public OptionalDouble calculateMeanMinTemp(List<WeatherRecord> records) {
        return valuesOf(records, WeatherRecord::getMinTemperature).average();
    }

    public OptionalDouble calculateMaxTemp(List<WeatherRecord> records) {
        return valuesOf(records, WeatherRecord::getMaxTemperature).max();
    }

    public OptionalDouble calculateMinTemp(List<WeatherRecord> records) {
        return valuesOf(records, WeatherRecord::getMinTemperature).min();
    }

    public OptionalDouble calculatePrecipitationSum(List<WeatherRecord> records) {
        return valuesOf(records, WeatherRecord::getPrecipitationSum).reduce(Double::sum);
    }

    public OptionalDouble calculateWindSpeedMax(List<WeatherRecord> records) {
        return valuesOf(records, WeatherRecord::getMaxWindSpeed).max();
    }

    public static final Predicate<WeatherRecord> IS_HOT_DAY =
            r -> r.getMaxTemperature() != null && r.getMaxTemperature() >= 30.0;

    public static final Predicate<WeatherRecord> IS_COLD_DAY =
            r -> r.getMinTemperature() != null && r.getMinTemperature() < 5.0;

    public static final Predicate<WeatherRecord> IS_RAINY_DAY =
            r -> r.getPrecipitationSum() != null && r.getPrecipitationSum() >= 10.0;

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

    public Double calculateNumOfHotDaysOrNull (List<WeatherRecord> records) {
        if (records.stream().noneMatch(r -> r.getMaxTemperature() != null)){
            return Double.NaN;
        }
        return (double)countDays(records, IS_HOT_DAY);
    }

    public long calculateNumOfRainyDays(List<WeatherRecord> records) {
        return countDays(records, IS_RAINY_DAY);
    }

    public Map<Boolean, Long> categorizeDays(List<WeatherRecord> records, Predicate<WeatherRecord> criteria) {
        return records.stream()
                .collect(Collectors.partitioningBy(criteria, Collectors.counting()));
    }

    public record MonthlyStats(OptionalDouble meanMaxTemp, OptionalDouble precipitationSum, OptionalLong hotDays) {}

    public Map<YearMonth, MonthlyStats> calculateMonthlyStats(List<WeatherRecord> records) {
        var tempStats = Collectors.filtering(
                (WeatherRecord r) -> r.getMaxTemperature() != null,
                Collectors.teeing(
                        Collectors.averagingDouble(WeatherRecord::getMaxTemperature),
                        Collectors.counting(),
                        (average, count) -> count == 0
                                ? OptionalDouble.empty()
                                : OptionalDouble.of(average)
                )
        );
        var precipStats = Collectors.filtering(
                (WeatherRecord r) -> r.getPrecipitationSum() != null,
                Collectors.summarizingDouble(WeatherRecord::getPrecipitationSum));
        var hotDays = Collectors.filtering(
                r -> r.getMaxTemperature() != null,
                Collectors.teeing(
                        Collectors.counting(),
                        Collectors.filtering(IS_HOT_DAY, Collectors.counting()),
                        (validCount, hotCount) -> validCount == 0
                                ? OptionalLong.empty()
                                : OptionalLong.of(hotCount)
                )
        );

        return records.stream()
                .collect(Collectors.groupingBy(
                        record -> YearMonth.from(record.getDate()),
                        TreeMap::new,
                        Collectors.teeing(
                                tempStats,
                                Collectors.teeing(precipStats, hotDays, Map::entry),
                                (t, ph) -> new MonthlyStats(
                                        t,
                                        ph.getKey().getCount() == 0 ? OptionalDouble.empty() : OptionalDouble.of(ph.getKey().getSum()),
                                        ph.getValue())
                        )
                ));
    }

    // Ορισμός των Comparators
    private static final Comparator<WeatherRecord> BY_MAX_TEMP_DESC =
            Comparator.comparing(WeatherRecord::getMaxTemperature, Comparator.reverseOrder());

    private static final Comparator<WeatherRecord> BY_MIN_TEMP_ASC =
            Comparator.comparing(WeatherRecord::getMinTemperature);

    private static final Comparator<WeatherRecord> BY_PRECIPITATION_DESC =
            Comparator.comparing(WeatherRecord::getPrecipitationSum, Comparator.reverseOrder());

    public Map<String, String> getHottestDays(List<WeatherRecord> records, int limit) {
        Locale greekLocale = Locale.forLanguageTag("el-GR");
        DateTimeFormatter greekDateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", greekLocale);
        return records.stream()
                .filter(r -> r.getMaxTemperature() != null)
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
                .filter(r -> r.getMinTemperature() != null)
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
                .filter(r -> r.getPrecipitationSum() != null)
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

        Comparator<Map.Entry<String, Double>> valueComparator = (left, right) -> {
            boolean leftMissing = Double.isNaN(left.getValue());
            boolean rightMissing = Double.isNaN(right.getValue());

            if (leftMissing != rightMissing) {
                return leftMissing ? 1 : -1;
            }

            int comparison = Double.compare(left.getValue(), right.getValue());
            return descending ? -comparison : comparison;
        };

        var recordsByCityId = allRecords.stream()
                .collect(Collectors.groupingBy(WeatherRecord::getCity_id));

        return recordsByCityId.entrySet().stream()
                .map(entry -> {
                    City city = cityRepository.findById(entry.getKey());
                    String cityName = (city != null) ? city.getName() : "Άγνωστη (" + entry.getKey() + ")";
                    double value = strategy.calculate(entry.getValue());
                    return Map.entry(cityName, value);
                })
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
                        .filter(r -> r.getMaxTemperature() != null)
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
