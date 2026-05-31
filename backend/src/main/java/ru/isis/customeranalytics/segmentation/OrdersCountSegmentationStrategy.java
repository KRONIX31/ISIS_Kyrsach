package ru.isis.customeranalytics.segmentation;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.isis.customeranalytics.domain.Customer;
import ru.isis.customeranalytics.dto.SegmentCriterion;
import ru.isis.customeranalytics.service.AnalyticsService;

@Component
@RequiredArgsConstructor
public class OrdersCountSegmentationStrategy implements SegmentationStrategy {
    private final AnalyticsService analyticsService;

    @Override
    public SegmentCriterion criterion() {
        return SegmentCriterion.ORDERS_COUNT;
    }

    @Override
    public String segment(Customer customer) {
        return analyticsService.ordersGroup(customer);
    }
}
