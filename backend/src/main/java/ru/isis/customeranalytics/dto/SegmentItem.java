package ru.isis.customeranalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SegmentItem {
    private String label;
    private long customersCount;
    private double percent;
    private double averageAge;
    private double averageOrders;
    private double averageCheck;
}
