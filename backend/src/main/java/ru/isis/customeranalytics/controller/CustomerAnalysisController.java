package ru.isis.customeranalytics.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.isis.customeranalytics.dto.AnalysisType;
import ru.isis.customeranalytics.dto.CustomerAnalysisResult;
import ru.isis.customeranalytics.dto.CustomerFilter;
import ru.isis.customeranalytics.service.CustomerAnalysisService;

@RestController
@RequestMapping("/customer-analysis")
@RequiredArgsConstructor
public class CustomerAnalysisController {
    private final CustomerAnalysisService customerAnalysisService;

    @GetMapping
    public CustomerAnalysisResult analyze(
        @ModelAttribute CustomerFilter filter,
        @RequestParam(defaultValue = "ABC") AnalysisType type
    ) {
        return customerAnalysisService.analyze(filter, type);
    }
}
