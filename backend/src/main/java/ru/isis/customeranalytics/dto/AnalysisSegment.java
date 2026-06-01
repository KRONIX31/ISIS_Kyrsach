package ru.isis.customeranalytics.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisSegment {
    private String label;
    private String description;
    private long customersCount;
    private double percent;
    private BigDecimal revenue;
    private double revenuePercent;
}
