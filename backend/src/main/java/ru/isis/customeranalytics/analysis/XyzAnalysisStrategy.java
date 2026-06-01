package ru.isis.customeranalytics.analysis;

import java.math.BigDecimal;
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
public class XyzAnalysisStrategy implements CustomerAnalysisStrategy {
    @Override
    public AnalysisType type() {
        return AnalysisType.XYZ;
    }

    @Override
    public CustomerAnalysisResult analyze(List<Customer> customers) {
        BigDecimal totalRevenue = AnalysisSupport.totalRevenue(customers);
        Map<String, List<Customer>> groups = customers.stream()
            .collect(Collectors.groupingBy(AnalysisSupport::xyzGroup));

        List<AnalysisSegment> segments = new LinkedHashMap<String, String>() {{
            put("X", "Стабильная покупательская активность");
            put("Y", "Средняя вариативность покупок");
            put("Z", "Нестабильная или разовая активность");
        }}.entrySet().stream()
            .map(entry -> toSegment(entry.getKey(), entry.getValue(), groups.getOrDefault(entry.getKey(), List.of()), customers.size(), totalRevenue))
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
}
