package ru.isis.customeranalytics.segmentation;

import java.time.format.DateTimeFormatter;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;
import ru.isis.customeranalytics.domain.Customer;
import ru.isis.customeranalytics.dto.SegmentCriterion;

@Component
@NoArgsConstructor
public class RegistrationPeriodSegmentationStrategy implements SegmentationStrategy {
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");

    @Override
    public SegmentCriterion criterion() {
        return SegmentCriterion.REGISTRATION_PERIOD;
    }

    @Override
    public String segment(Customer customer) {
        return customer.getRegistrationDate().format(MONTH_FORMAT);
    }
}
