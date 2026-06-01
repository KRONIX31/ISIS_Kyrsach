package ru.isis.customeranalytics.analysis;

import java.util.List;
import ru.isis.customeranalytics.domain.Customer;
import ru.isis.customeranalytics.dto.AnalysisType;
import ru.isis.customeranalytics.dto.CustomerAnalysisResult;

public interface CustomerAnalysisStrategy {
    AnalysisType type();

    CustomerAnalysisResult analyze(List<Customer> customers);
}
