package org.example.financeapp.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class BudgetStatusDTO {
    private String categoryName;
    private BigDecimal limitAmount;
    private BigDecimal currentSpending;
    private int usagePercentage;
    private String statusColor; // e.g., "success", "warning", "danger"
}
