package org.example.financeapp.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BudgetStatusDTO {

    private String categoryName;

    private BigDecimal limit;

    private BigDecimal spent;

    private int percentage;

    private String statusColor;
}
