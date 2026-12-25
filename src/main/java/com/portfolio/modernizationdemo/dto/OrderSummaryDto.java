package com.portfolio.modernizationdemo.dto;

import java.math.BigDecimal;

public record OrderSummaryDto(
        Long orderId,
        String customerName,
        String customerTier,
        int itemCount,
        BigDecimal totalAmount,
        String status,
        String threadInfo
) {}
