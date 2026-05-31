package ru.isis.customeranalytics.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.isis.customeranalytics.dto.AnalyticsSummary;
import ru.isis.customeranalytics.dto.CustomerFilter;
import ru.isis.customeranalytics.service.AnalyticsService;

@RestController
@RequestMapping("/analytics")
@RequiredArgsConstructor
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    @GetMapping("/summary")
    public AnalyticsSummary summary(@ModelAttribute CustomerFilter filter) {
        return analyticsService.summarize(filter);
    }
}
