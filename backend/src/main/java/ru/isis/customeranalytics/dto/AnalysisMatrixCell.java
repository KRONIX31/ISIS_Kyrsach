package ru.isis.customeranalytics.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisMatrixCell {
    private String abcGroup;
    private String xyzGroup;
    private String label;
    private long customersCount;
    private double percent;
    private BigDecimal revenue;
    private double revenuePercent;
}
