package ru.isis.customeranalytics.dto;

import jakarta.validation.constraints.*;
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
    @PastOrPresent
    private LocalDate registrationDate;

    @NotNull
    @Min(0)
    private Integer ordersCount;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal averageCheck;

    @NotNull
    @PastOrPresent()
    private LocalDate lastOrderDate;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal monthlyOrdersStdDev;

    @AssertTrue(message = "Дата последнего заказа не может быть раньше даты регистрации")
    public boolean isLastOrderDateValid() {
        if (lastOrderDate == null || registrationDate == null) return true;
        return !lastOrderDate.isBefore(registrationDate);
    }
}
