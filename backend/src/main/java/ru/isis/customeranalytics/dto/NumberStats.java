package ru.isis.customeranalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NumberStats {
    private String metric;
    private long count;
    private double min;
    private double max;
    private double average;
    private double median;
    private double mode;
}
