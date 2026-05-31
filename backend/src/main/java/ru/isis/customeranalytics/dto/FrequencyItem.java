package ru.isis.customeranalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FrequencyItem {
    private String label;
    private long count;
    private double percent;
}
