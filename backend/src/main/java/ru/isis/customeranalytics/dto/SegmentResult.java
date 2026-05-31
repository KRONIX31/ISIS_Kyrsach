package ru.isis.customeranalytics.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SegmentResult {
    private SegmentCriterion criterion;
    private long totalCustomers;
    private List<SegmentItem> segments;
}
