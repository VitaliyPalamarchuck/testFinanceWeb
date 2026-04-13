package org.example.financeapp.controller;

import org.example.financeapp.model.User;
import org.example.financeapp.model.dto.BudgetStatusDTO;
import org.example.financeapp.repository.UserRepository;
import org.example.financeapp.service.FinanceService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class DashboardController {

    private final FinanceService financeService;
    private final UserRepository userRepository;

    public DashboardController(FinanceService financeService, UserRepository userRepository) {
        this.financeService = financeService;
        this.userRepository = userRepository;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found in database"));

        BigDecimal totalBalance = financeService.calculateTotalBalance(user.getId());
        List<BudgetStatusDTO> budgetStatus = financeService.getBudgetStatus(user.getId());

        model.addAttribute("totalBalance", totalBalance);
        model.addAttribute("budgetStatus", budgetStatus);
        // model.addAttribute("recentTransactions", transactionRepository.findTop5ByUserIdOrderByDateDesc(user.getId()));

        return "dashboard";
    }
}
