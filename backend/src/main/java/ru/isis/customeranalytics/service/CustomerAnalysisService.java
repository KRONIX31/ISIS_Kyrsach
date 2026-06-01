package ru.isis.customeranalytics.service;

import jakarta.annotation.PostConstruct;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.isis.customeranalytics.analysis.CustomerAnalysisStrategy;
import ru.isis.customeranalytics.domain.Customer;
import ru.isis.customeranalytics.dto.AnalysisType;
import ru.isis.customeranalytics.dto.CustomerAnalysisResult;
import ru.isis.customeranalytics.dto.CustomerFilter;

@Service
@RequiredArgsConstructor
public class CustomerAnalysisService {
    private final CustomerService customerService;
    private final List<CustomerAnalysisStrategy> analysisStrategies;
    private final Map<AnalysisType, CustomerAnalysisStrategy> strategies = new EnumMap<>(AnalysisType.class);

    @PostConstruct
    void initStrategies() {
        analysisStrategies.forEach(strategy -> strategies.put(strategy.type(), strategy));
    }

    @Transactional(readOnly = true)
    public CustomerAnalysisResult analyze(CustomerFilter filter, AnalysisType type) {
        CustomerAnalysisStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalArgumentException("Customer analysis strategy not found: " + type);
        }
        List<Customer> customers = customerService.findEntities(filter);
        return strategy.analyze(customers);
    }
}
