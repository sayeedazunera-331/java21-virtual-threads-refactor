package com.portfolio.modernizationdemo.controller;

import com.portfolio.modernizationdemo.dto.OrderSummaryDto;
import com.portfolio.modernizationdemo.service.OrderReportingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class OrderReportController {

    private final OrderReportingService reportingService;

    @GetMapping("/legacy")
    public List<OrderSummaryDto> legacyReport() {
        return reportingService.getLegacyOrderReport();
    }

    @GetMapping("/modern")
    public List<OrderSummaryDto> modernReport() {
        return reportingService.getModernOrderReport();
    }
}
