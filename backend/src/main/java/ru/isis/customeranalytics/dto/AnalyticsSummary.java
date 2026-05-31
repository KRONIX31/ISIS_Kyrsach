package ru.isis.customeranalytics.dto;

import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsSummary {
    private long totalCustomers;
    private long totalOrders;
    private double averageOrdersPerCustomer;
    private double averageCheck;
    private Map<String, NumberStats> numericStats;
    private List<FrequencyItem> genderDistribution;
    private List<FrequencyItem> regionDistribution;
    private List<FrequencyItem> ageGroupDistribution;
    private List<FrequencyItem> ordersGroupDistribution;
    private List<FrequencyItem> registrationMonthDistribution;
}
