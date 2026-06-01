package ru.isis.customeranalytics.analysis;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import ru.isis.customeranalytics.domain.Customer;
import ru.isis.customeranalytics.dto.AnalysisMatrixCell;
import ru.isis.customeranalytics.dto.AnalysisSegment;
import ru.isis.customeranalytics.dto.AnalysisType;
import ru.isis.customeranalytics.dto.CustomerAnalysisResult;

@Component
public class AbcXyzAnalysisStrategy implements CustomerAnalysisStrategy {
    @Override
    public AnalysisType type() {
        return AnalysisType.ABC_XYZ;
    }

    @Override
    public CustomerAnalysisResult analyze(List<Customer> customers) {
        BigDecimal totalRevenue = AnalysisSupport.totalRevenue(customers);
        Map<Long, String> abcGroups = classifyAbc(customers, totalRevenue);
        Map<String, List<Customer>> matrixGroups = initialMatrix();

        for (Customer customer : customers) {
            String label = abcGroups.get(customer.getId()) + AnalysisSupport.xyzGroup(customer);
            matrixGroups.get(label).add(customer);
        }

        List<AnalysisMatrixCell> matrix = matrixGroups.entrySet().stream()
            .map(entry -> toCell(entry.getKey(), entry.getValue(), customers.size(), totalRevenue))
            .toList();
        List<AnalysisSegment> segments = matrix.stream()
            .map(cell -> new AnalysisSegment(
                cell.getLabel(),
                matrixDescription(cell.getLabel()),
                cell.getCustomersCount(),
                cell.getPercent(),
                cell.getRevenue(),
                cell.getRevenuePercent()
            ))
            .toList();

        return new CustomerAnalysisResult(type(), customers.size(), totalRevenue, segments, matrix);
    }

    private Map<Long, String> classifyAbc(List<Customer> customers, BigDecimal totalRevenue) {
        Map<Long, String> result = new LinkedHashMap<>();
        BigDecimal cumulativeRevenue = BigDecimal.ZERO;
        for (Customer customer : customers.stream()
            .sorted(Comparator.comparing(AnalysisSupport::revenue).reversed())
            .toList()) {
            cumulativeRevenue = cumulativeRevenue.add(AnalysisSupport.revenue(customer));
            result.put(customer.getId(), AnalysisSupport.abcGroup(AnalysisSupport.revenuePercent(cumulativeRevenue, totalRevenue)));
        }
        return result;
    }

    private Map<String, List<Customer>> initialMatrix() {
        Map<String, List<Customer>> matrix = new LinkedHashMap<>();
        for (String abc : List.of("A", "B", "C")) {
            for (String xyz : List.of("X", "Y", "Z")) {
                matrix.put(abc + xyz, new ArrayList<>());
            }
        }
        return matrix;
    }

    private AnalysisMatrixCell toCell(String label, List<Customer> customers, long totalCustomers, BigDecimal totalRevenue) {
        BigDecimal revenue = AnalysisSupport.totalRevenue(customers);
        return new AnalysisMatrixCell(
            label.substring(0, 1),
            label.substring(1),
            label,
            customers.size(),
            AnalysisSupport.percent(customers.size(), totalCustomers),
            revenue,
            AnalysisSupport.revenuePercent(revenue, totalRevenue)
        );
    }

    private String matrixDescription(String label) {
        return switch (label) {
            case "AX" -> "Самые ценные и стабильные клиенты";
            case "AY" -> "Ценные клиенты со средней стабильностью";
            case "AZ" -> "Ценные, но нестабильные клиенты";
            case "BX" -> "Средняя ценность и стабильный спрос";
            case "BY" -> "Средняя ценность и средняя стабильность";
            case "BZ" -> "Средняя ценность, нестабильный спрос";
            case "CX" -> "Низкая ценность, но стабильная активность";
            case "CY" -> "Низкая ценность и средняя стабильность";
            default -> "Низкая ценность и нестабильная активность";
        };
    }
}
