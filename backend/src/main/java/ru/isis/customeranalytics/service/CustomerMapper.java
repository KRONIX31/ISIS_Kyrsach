package ru.isis.customeranalytics.service;

import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;
import ru.isis.customeranalytics.domain.Customer;
import ru.isis.customeranalytics.dto.CustomerRequest;
import ru.isis.customeranalytics.dto.CustomerResponse;

@Component
@NoArgsConstructor
public class CustomerMapper {
    public Customer toEntity(CustomerRequest request) {
        Customer customer = new Customer();
        updateEntity(customer, request);
        return customer;
    }

    public void updateEntity(Customer customer, CustomerRequest request) {
        customer.setAge(request.getAge());
        customer.setGender(request.getGender());
        customer.setRegion(request.getRegion().trim());
        customer.setRegistrationDate(request.getRegistrationDate());
        customer.setOrdersCount(request.getOrdersCount());
        customer.setAverageCheck(request.getAverageCheck());
        customer.setLastOrderDate(request.getLastOrderDate());
        customer.setMonthlyOrdersStdDev(request.getMonthlyOrdersStdDev());
    }

    public CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
            customer.getId(),
            customer.getAge(),
            customer.getGender(),
            customer.getRegion(),
            customer.getRegistrationDate(),
            customer.getOrdersCount(),
            customer.getAverageCheck(),
            customer.getLastOrderDate(),
            customer.getMonthlyOrdersStdDev(),
            customer.getCreatedAt(),
            customer.getUpdatedAt()
        );
    }
}
