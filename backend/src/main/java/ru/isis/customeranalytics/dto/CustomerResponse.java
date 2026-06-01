package ru.isis.customeranalytics.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.isis.customeranalytics.domain.Gender;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponse {
    private Long id;
    private Integer age;
    private Gender gender;
    private String region;
    private LocalDate registrationDate;
    private Integer ordersCount;
    private BigDecimal averageCheck;
    private LocalDate lastOrderDate;
    private BigDecimal monthlyOrdersStdDev;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
