package ru.isis.customeranalytics.service;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.isis.customeranalytics.domain.Customer;
import ru.isis.customeranalytics.dto.AnalyticsSummary;
import ru.isis.customeranalytics.dto.CustomerFilter;
import ru.isis.customeranalytics.dto.FrequencyItem;
import ru.isis.customeranalytics.dto.NumberStats;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");

    private final CustomerService customerService;

    @Transactional(readOnly = true)
    public AnalyticsSummary summarize(CustomerFilter filter) {
        List<Customer> customers = customerService.findEntities(filter);
        long totalCustomers = customers.size();
        long totalOrders = customers.stream().mapToLong(Customer::getOrdersCount).sum();
        double averageOrders = average(customers, customer -> customer.getOrdersCount().doubleValue());
        double averageCheck = customers.stream()
            .map(Customer::getAverageCheck)
            .mapToDouble(BigDecimal::doubleValue)
            .average()
            .orElse(0);

        Map<String, NumberStats> numericStats = new LinkedHashMap<>();
        numericStats.put("age", StatisticsCalculator.calculate("Возраст", customers.stream()
            .map(customer -> customer.getAge().doubleValue())
            .toList()));
        numericStats.put("ordersCount", StatisticsCalculator.calculate("Количество заказов", customers.stream()
            .map(customer -> customer.getOrdersCount().doubleValue())
            .toList()));
        numericStats.put("averageCheck", StatisticsCalculator.calculate("Средний чек", customers.stream()
            .map(customer -> customer.getAverageCheck().doubleValue())
            .toList()));

        return new AnalyticsSummary(
            totalCustomers,
            totalOrders,
            averageOrders,
            averageCheck,
            numericStats,
            frequencies(customers, customer -> customer.getGender().name()),
            frequencies(customers, Customer::getRegion),
            frequencies(customers, this::ageGroup),
            frequencies(customers, this::ordersGroup),
            frequenciesByLabel(customers, customer -> customer.getRegistrationDate().format(MONTH_FORMAT))
        );
    }

    public List<FrequencyItem> frequencies(List<Customer> customers, Function<Customer, String> classifier) {
        long total = customers.size();
        return customers.stream()
            .collect(Collectors.groupingBy(classifier, Collectors.counting()))
            .entrySet()
            .stream()
            .map(entry -> new FrequencyItem(entry.getKey(), entry.getValue(), percent(entry.getValue(), total)))
            .sorted(Comparator.comparingLong(FrequencyItem::getCount).reversed().thenComparing(FrequencyItem::getLabel))
            .toList();
    }

    public List<FrequencyItem> frequenciesByLabel(List<Customer> customers, Function<Customer, String> classifier) {
        long total = customers.size();
        return customers.stream()
            .collect(Collectors.groupingBy(classifier, Collectors.counting()))
            .entrySet()
            .stream()
            .map(entry -> new FrequencyItem(entry.getKey(), entry.getValue(), percent(entry.getValue(), total)))
            .sorted(Comparator.comparing(FrequencyItem::getLabel))
            .toList();
    }

    public String ageGroup(Customer customer) {
        int age = customer.getAge();
        if (age < 18) {
            return "до 18";
        }
        if (age <= 24) {
            return "18-24";
        }
        if (age <= 34) {
            return "25-34";
        }
        if (age <= 44) {
            return "35-44";
        }
        if (age <= 54) {
            return "45-54";
        }
        return "55+";
    }

    public String ordersGroup(Customer customer) {
        int orders = customer.getOrdersCount();
        if (orders == 0) {
            return "0";
        }
        if (orders <= 2) {
            return "1-2";
        }
        if (orders <= 5) {
            return "3-5";
        }
        if (orders <= 10) {
            return "6-10";
        }
        return "11+";
    }

    public String averageCheckGroup(Customer customer) {
        double value = customer.getAverageCheck().doubleValue();
        if (value == 0) {
            return "0";
        }
        if (value < 2000) {
            return "до 2 000";
        }
        if (value < 5000) {
            return "2 000-4 999";
        }
        if (value < 10000) {
            return "5 000-9 999";
        }
        return "10 000+";
    }

    private double average(List<Customer> customers, Function<Customer, Double> extractor) {
        return customers.stream().mapToDouble(extractor::apply).average().orElse(0);
    }

    public static double percent(long value, long total) {
        if (total == 0) {
            return 0;
        }
        return Math.round((value * 10000D / total)) / 100D;
    }
}
