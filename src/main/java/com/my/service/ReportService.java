/*\n * Copyright 2025\n */
package com.my.service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public interface ReportService {
    Map<String, BigDecimal> getIncomeForCategoryByUserId(UUID userId);

    Map<String, BigDecimal> getExpensesForCategoryByUserId(UUID userId);

    Map<String, Map<String, BigDecimal>> getCategoryBudgetReport(UUID userId);
}
