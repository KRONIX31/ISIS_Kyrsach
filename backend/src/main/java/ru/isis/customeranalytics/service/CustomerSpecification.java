package ru.isis.customeranalytics.service;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import ru.isis.customeranalytics.domain.Customer;
import ru.isis.customeranalytics.dto.CustomerFilter;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CustomerSpecification {
    public static Specification<Customer> byFilter(CustomerFilter filter) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getGender() != null) {
                predicates.add(builder.equal(root.get("gender"), filter.getGender()));
            }
            if (filter.getRegion() != null && !filter.getRegion().isBlank()) {
                predicates.add(builder.like(builder.lower(root.get("region")), "%" + filter.getRegion().trim().toLowerCase() + "%"));
            }
            if (filter.getMinAge() != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("age"), filter.getMinAge()));
            }
            if (filter.getMaxAge() != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("age"), filter.getMaxAge()));
            }
            if (filter.getRegistrationFrom() != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("registrationDate"), filter.getRegistrationFrom()));
            }
            if (filter.getRegistrationTo() != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("registrationDate"), filter.getRegistrationTo()));
            }
            if (filter.getMinOrders() != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("ordersCount"), filter.getMinOrders()));
            }
            if (filter.getMaxOrders() != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("ordersCount"), filter.getMaxOrders()));
            }
            if (filter.getMinAverageCheck() != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("averageCheck"), filter.getMinAverageCheck()));
            }
            if (filter.getMaxAverageCheck() != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("averageCheck"), filter.getMaxAverageCheck()));
            }

            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
