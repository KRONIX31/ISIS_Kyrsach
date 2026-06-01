package ru.isis.customeranalytics.analysis;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import ru.isis.customeranalytics.domain.Customer;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class AnalysisSupport {
    static BigDecimal revenue(Customer customer) {
        return customer.getAverageCheck().multiply(BigDecimal.valueOf(customer.getOrdersCount()));
    }

    static BigDecimal totalRevenue(Collection<Customer> customers) {
        return customers.stream()
            .map(AnalysisSupport::revenue)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    static double percent(long value, long total) {
        if (total == 0) {
            return 0;
        }
        return Math.round(value * 10000D / total) / 100D;
    }

    static double revenuePercent(BigDecimal value, BigDecimal total) {
        if (total.compareTo(BigDecimal.ZERO) == 0) {
            return 0;
        }
        return value.multiply(BigDecimal.valueOf(100))
            .divide(total, 4, RoundingMode.HALF_UP)
            .setScale(2, RoundingMode.HALF_UP)
            .doubleValue();
    }

    static String abcGroup(double cumulativeRevenuePercent) {
        if (cumulativeRevenuePercent <= 80) {
            return "A";
        }
        if (cumulativeRevenuePercent <= 95) {
            return "B";
        }
        return "C";
    }

    static String xyzGroup(Customer customer) {
        if (customer.getOrdersCount() == 0) {
            return "Z";
        }
        long activeMonths = Math.max(1, ChronoUnit.MONTHS.between(
            customer.getRegistrationDate().withDayOfMonth(1),
            customer.getLastOrderDate().withDayOfMonth(1)
        ) + 1);
        double averageMonthlyOrders = customer.getOrdersCount() / (double) activeMonths;
        double coefficient = customer.getMonthlyOrdersStdDev().doubleValue() / Math.max(1D, averageMonthlyOrders);

        if (coefficient <= 0.10) {
            return "X";
        }
        if (coefficient <= 0.25) {
            return "Y";
        }
        return "Z";
    }

    static int recencyScore(Customer customer) {
        long days = ChronoUnit.DAYS.between(customer.getLastOrderDate(), LocalDate.now());
        if (days <= 30) return 5;
        if (days <= 60) return 4;
        if (days <= 120) return 3;
        if (days <= 240) return 2;
        return 1;
    }

    static int frequencyScore(Customer customer) {
        int orders = customer.getOrdersCount();
        if (orders >= 20) return 5;
        if (orders >= 10) return 4;
        if (orders >= 5) return 3;
        if (orders >= 2) return 2;
        return 1;
    }

    static int monetaryScore(Customer customer) {
        BigDecimal revenue = revenue(customer);
        if (revenue.compareTo(BigDecimal.valueOf(100_000)) >= 0) return 5;
        if (revenue.compareTo(BigDecimal.valueOf(50_000)) >= 0) return 4;
        if (revenue.compareTo(BigDecimal.valueOf(20_000)) >= 0) return 3;
        if (revenue.compareTo(BigDecimal.valueOf(5_000)) >= 0) return 2;
        return 1;
    }
}
