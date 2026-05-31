package ru.isis.customeranalytics.segmentation;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.isis.customeranalytics.domain.Customer;
import ru.isis.customeranalytics.dto.SegmentCriterion;
import ru.isis.customeranalytics.service.AnalyticsService;

@Component
@RequiredArgsConstructor
public class AgeGroupSegmentationStrategy implements SegmentationStrategy {
    private final AnalyticsService analyticsService;

    @Override
    public SegmentCriterion criterion() {
        return SegmentCriterion.AGE_GROUP;
    }

    @Override
    public String segment(Customer customer) {
        return analyticsService.ageGroup(customer);
    }
}
