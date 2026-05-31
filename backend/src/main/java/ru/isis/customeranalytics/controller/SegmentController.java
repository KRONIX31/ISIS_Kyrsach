package ru.isis.customeranalytics.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.isis.customeranalytics.dto.CustomerFilter;
import ru.isis.customeranalytics.dto.SegmentCriterion;
import ru.isis.customeranalytics.dto.SegmentResult;
import ru.isis.customeranalytics.service.SegmentService;

@RestController
@RequestMapping("/segments")
@RequiredArgsConstructor
public class SegmentController {
    private final SegmentService segmentService;

    @GetMapping
    public SegmentResult segment(
        @ModelAttribute CustomerFilter filter,
        @RequestParam(defaultValue = "REGION") SegmentCriterion criterion
    ) {
        return segmentService.segment(filter, criterion);
    }
}
