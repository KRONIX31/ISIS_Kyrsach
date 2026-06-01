package ru.isis.customeranalytics.analysis;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import ru.isis.customeranalytics.domain.Customer;
import ru.isis.customeranalytics.dto.AnalysisSegment;
import ru.isis.customeranalytics.dto.AnalysisType;
import ru.isis.customeranalytics.dto.CustomerAnalysisResult;

@Component
public class RfmAnalysisStrategy implements CustomerAnalysisStrategy {
    @Override
    public AnalysisType type() {
        return AnalysisType.RFM;
    }

    @Override
    public CustomerAnalysisResult analyze(List<Customer> customers) {
        BigDecimal totalRevenue = AnalysisSupport.totalRevenue(customers);
        Map<String, List<Customer>> groups = customers.stream()
            .collect(Collectors.groupingBy(this::rfmSegment));

        List<AnalysisSegment> segments = descriptions().entrySet().stream()
            .map(entry -> toSegment(entry.getKey(), entry.getValue(), groups.getOrDefault(entry.getKey(), List.of()), customers.size(), totalRevenue))
            .sorted(Comparator.comparing(AnalysisSegment::getCustomersCount).reversed())
            .toList();

        return new CustomerAnalysisResult(type(), customers.size(), totalRevenue, segments, List.of());
    }

    private String rfmSegment(Customer customer) {
        int totalScore = AnalysisSupport.recencyScore(customer)
            + AnalysisSupport.frequencyScore(customer)
            + AnalysisSupport.monetaryScore(customer);
        if (totalScore >= 13) return "Чемпионы";
        if (totalScore >= 10) return "Лояльные";
        if (totalScore >= 7) return "Перспективные";
        if (totalScore >= 4) return "В зоне риска";
        return "Потерянные";
    }

    private Map<String, String> descriptions() {
        Map<String, String> descriptions = new LinkedHashMap<>();
        descriptions.put("Чемпионы", "Недавно покупали, часто покупают и дают высокую выручку");
        descriptions.put("Лояльные", "Хорошая частота и денежная ценность");
        descriptions.put("Перспективные", "Есть потенциал роста через CRM-активности");
        descriptions.put("В зоне риска", "Давно не покупали или снизили активность");
        descriptions.put("Потерянные", "Минимальная текущая ценность");
        return descriptions;
    }

    private AnalysisSegment toSegment(
        String label,
        String description,
        List<Customer> customers,
        long totalCustomers,
        BigDecimal totalRevenue
    ) {
        BigDecimal revenue = AnalysisSupport.totalRevenue(customers);
        return new AnalysisSegment(
            label,
            description,
            customers.size(),
            AnalysisSupport.percent(customers.size(), totalCustomers),
            revenue,
            AnalysisSupport.revenuePercent(revenue, totalRevenue)
        );
    }
}
