package ru.isis.customeranalytics.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;
import ru.isis.customeranalytics.domain.Gender;

@Data
public class CustomerFilter {
    private Gender gender;
    private String region;
    private Integer minAge;
    private Integer maxAge;
    private LocalDate registrationFrom;
    private LocalDate registrationTo;
    private Integer minOrders;
    private Integer maxOrders;
    private BigDecimal minAverageCheck;
    private BigDecimal maxAverageCheck;
}
