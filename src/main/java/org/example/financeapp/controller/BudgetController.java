package org.example.financeapp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BudgetController {

    @GetMapping("/budgets")
    public String budgets() {
        // In a real scenario, you would pass data from a service to the model
        return "budgets";
    }
}
