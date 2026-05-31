package ru.isis.customeranalytics.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.isis.customeranalytics.domain.Customer;
import ru.isis.customeranalytics.dto.CustomerFilter;
import ru.isis.customeranalytics.dto.CustomerRequest;
import ru.isis.customeranalytics.dto.CustomerResponse;
import ru.isis.customeranalytics.repository.CustomerRepository;

@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepository repository;
    private final CustomerMapper mapper;

    @Transactional(readOnly = true)
    public List<CustomerResponse> find(CustomerFilter filter) {
        return repository.findAll(CustomerSpecification.byFilter(filter))
            .stream()
            .map(mapper::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<Customer> findEntities(CustomerFilter filter) {
        return repository.findAll(CustomerSpecification.byFilter(filter));
    }

    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + id));
        mapper.updateEntity(customer, request);
        return mapper.toResponse(customer);
    }

    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Transactional
    public void deleteAll() {
        repository.deleteAllInBatch();
    }
}
