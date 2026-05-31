package ru.isis.customeranalytics.service;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.isis.customeranalytics.domain.Customer;
import ru.isis.customeranalytics.dto.CustomerFilter;
import ru.isis.customeranalytics.dto.SegmentCriterion;
import ru.isis.customeranalytics.dto.SegmentItem;
import ru.isis.customeranalytics.dto.SegmentResult;
import ru.isis.customeranalytics.segmentation.SegmentationStrategy;

@Service
@RequiredArgsConstructor
public class SegmentService {
    private final CustomerService customerService;
    private final List<SegmentationStrategy> segmentationStrategies;
    private final Map<SegmentCriterion, SegmentationStrategy> strategies = new EnumMap<>(SegmentCriterion.class);

    @PostConstruct
    void initStrategies() {
        segmentationStrategies.forEach(strategy -> strategies.put(strategy.criterion(), strategy));
    }

    @Transactional(readOnly = true)
    public SegmentResult segment(CustomerFilter filter, SegmentCriterion criterion) {
        SegmentationStrategy strategy = strategies.get(criterion);
        if (strategy == null) {
            throw new IllegalArgumentException("Segmentation strategy not found: " + criterion);
        }

        List<Customer> customers = customerService.findEntities(filter);
        long total = customers.size();
        List<SegmentItem> segments = customers.stream()
            .collect(Collectors.groupingBy(strategy::segment))
            .entrySet()
            .stream()
            .map(entry -> toSegment(entry.getKey(), entry.getValue(), total))
            .sorted(Comparator.comparingLong(SegmentItem::getCustomersCount).reversed().thenComparing(SegmentItem::getLabel))
            .toList();

        return new SegmentResult(criterion, total, segments);
    }

    private SegmentItem toSegment(String label, List<Customer> customers, long total) {
        return new SegmentItem(
            label,
            customers.size(),
            AnalyticsService.percent(customers.size(), total),
            customers.stream().mapToInt(Customer::getAge).average().orElse(0),
            customers.stream().mapToInt(Customer::getOrdersCount).average().orElse(0),
            customers.stream().map(Customer::getAverageCheck).mapToDouble(BigDecimal::doubleValue).average().orElse(0)
        );
    }
}
