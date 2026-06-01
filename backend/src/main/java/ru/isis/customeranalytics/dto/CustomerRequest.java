package ru.isis.customeranalytics.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.isis.customeranalytics.domain.Gender;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRequest {
    @NotNull
    @Min(0)
    @Max(120)
    private Integer age;

    @NotNull
    private Gender gender;

    @NotBlank
    private String region;

    @NotNull
    private LocalDate registrationDate;

    @NotNull
    @Min(0)
    private Integer ordersCount;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal averageCheck;

    @NotNull
    private LocalDate lastOrderDate;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal monthlyOrdersStdDev;
}
