package ru.isis.customeranalytics.analysis;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import ru.isis.customeranalytics.domain.Customer;
import ru.isis.customeranalytics.dto.AnalysisSegment;
import ru.isis.customeranalytics.dto.AnalysisType;
import ru.isis.customeranalytics.dto.CustomerAnalysisResult;

@Component
public class AbcAnalysisStrategy implements CustomerAnalysisStrategy {
    @Override
    public AnalysisType type() {
        return AnalysisType.ABC;
    }

    @Override
    public CustomerAnalysisResult analyze(List<Customer> customers) {
        BigDecimal totalRevenue = AnalysisSupport.totalRevenue(customers);
        Map<String, List<Customer>> groups = new LinkedHashMap<>();
        groups.put("A", new ArrayList<>());
        groups.put("B", new ArrayList<>());
        groups.put("C", new ArrayList<>());

        BigDecimal cumulativeRevenue = BigDecimal.ZERO;
        for (Customer customer : customers.stream()
            .sorted(Comparator.comparing(AnalysisSupport::revenue).reversed())
            .toList()) {
            cumulativeRevenue = cumulativeRevenue.add(AnalysisSupport.revenue(customer));
            String group = AnalysisSupport.abcGroup(AnalysisSupport.revenuePercent(cumulativeRevenue, totalRevenue));
            groups.get(group).add(customer);
        }

        List<AnalysisSegment> segments = groups.entrySet().stream()
            .map(entry -> toSegment(entry.getKey(), description(entry.getKey()), entry.getValue(), customers.size(), totalRevenue))
            .toList();

        return new CustomerAnalysisResult(type(), customers.size(), totalRevenue, segments, List.of());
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

    private String description(String group) {
        return switch (group) {
            case "A" -> "Клиенты, формирующие около 80% выручки";
            case "B" -> "Клиенты следующего уровня значимости";
            default -> "Длинный хвост клиентской базы";
        };
    }
}
