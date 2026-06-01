package ru.isis.customeranalytics.dto;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerAnalysisResult {
    private AnalysisType type;
    private long totalCustomers;
    private BigDecimal totalRevenue;
    private List<AnalysisSegment> segments;
    private List<AnalysisMatrixCell> matrix;
}
