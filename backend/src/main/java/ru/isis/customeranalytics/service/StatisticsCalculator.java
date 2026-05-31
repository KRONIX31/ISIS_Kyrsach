package ru.isis.customeranalytics.service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import ru.isis.customeranalytics.dto.NumberStats;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StatisticsCalculator {
    public static NumberStats calculate(String metric, List<Double> values) {
        List<Double> sorted = values.stream()
            .filter(value -> value != null && !value.isNaN() && !value.isInfinite())
            .sorted()
            .toList();

        if (sorted.isEmpty()) {
            return new NumberStats(metric, 0, 0, 0, 0, 0, 0);
        }

        double min = sorted.get(0);
        double max = sorted.get(sorted.size() - 1);
        double average = sorted.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double median = median(sorted);
        double mode = mode(sorted);

        return new NumberStats(metric, sorted.size(), min, max, average, median, mode);
    }

    private static double median(List<Double> sorted) {
        int size = sorted.size();
        if (size % 2 == 1) {
            return sorted.get(size / 2);
        }
        return (sorted.get(size / 2 - 1) + sorted.get(size / 2)) / 2;
    }

    private static double mode(List<Double> sorted) {
        return sorted.stream()
            .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
            .entrySet()
            .stream()
            .max(Comparator.<Map.Entry<Double, Long>>comparingLong(Map.Entry::getValue)
                .thenComparing(Map.Entry::getKey, Comparator.reverseOrder()))
            .map(Map.Entry::getKey)
            .orElse(0D);
    }
}
