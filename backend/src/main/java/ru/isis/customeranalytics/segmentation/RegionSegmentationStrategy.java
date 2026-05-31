package ru.isis.customeranalytics.segmentation;

import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;
import ru.isis.customeranalytics.domain.Customer;
import ru.isis.customeranalytics.dto.SegmentCriterion;

@Component
@NoArgsConstructor
public class RegionSegmentationStrategy implements SegmentationStrategy {
    @Override
    public SegmentCriterion criterion() {
        return SegmentCriterion.REGION;
    }

    @Override
    public String segment(Customer customer) {
        return customer.getRegion();
    }
}
