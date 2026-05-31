package ru.isis.customeranalytics.segmentation;

import ru.isis.customeranalytics.domain.Customer;
import ru.isis.customeranalytics.dto.SegmentCriterion;

public interface SegmentationStrategy {
    SegmentCriterion criterion();

    String segment(Customer customer);
}
