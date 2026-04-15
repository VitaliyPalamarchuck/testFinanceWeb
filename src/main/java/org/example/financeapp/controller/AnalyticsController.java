package org.example.financeapp.controller;

import org.example.financeapp.model.User;
import org.example.financeapp.model.dto.CategoryChartDTO;
import org.example.financeapp.model.dto.MonthlySummaryDTO;
import org.example.financeapp.repository.UserRepository;
import org.example.financeapp.service.AnalyticsService;
import org.example.financeapp.service.CurrencyService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class AnalyticsController {

    private final UserRepository userRepository;
    private final AnalyticsService analyticsService;
    private final CurrencyService currencyService;

    public AnalyticsController(UserRepository userRepository,
                               AnalyticsService analyticsService,
                               CurrencyService currencyService) {
        this.userRepository = userRepository;
        this.analyticsService = analyticsService;
        this.currencyService = currencyService;
    }

    @GetMapping("/analytics")
    public String analytics(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        String userCurrency = user.getCurrency() == null ? "UAH" : user.getCurrency();

        List<CategoryChartDTO> expenseByCategory = analyticsService.getExpenseByCategory(user.getId()).stream()
                .map(dto -> new CategoryChartDTO(
                        dto.getLabel(),
                        currencyService.convert(dto.getValue(), "UAH", userCurrency)
                ))
                .toList();

        List<CategoryChartDTO> incomeByCategory = analyticsService.getIncomeByCategory(user.getId()).stream()
                .map(dto -> new CategoryChartDTO(
                        dto.getLabel(),
                        currencyService.convert(dto.getValue(), "UAH", userCurrency)
                ))
                .toList();

        List<MonthlySummaryDTO> monthlySummary = analyticsService.getMonthlySummary(user.getId()).stream()
                .map(dto -> new MonthlySummaryDTO(
                        dto.getMonthLabel(),
                        currencyService.convert(dto.getIncome(), "UAH", userCurrency),
                        currencyService.convert(dto.getExpenses(), "UAH", userCurrency)
                ))
                .toList();

        BigDecimal totalIncome = currencyService.convert(
                analyticsService.getMonthlySummary(user.getId()).stream()
                        .map(MonthlySummaryDTO::getIncome)
                        .reduce(BigDecimal.ZERO, BigDecimal::add),
                "UAH",
                userCurrency
        );

        BigDecimal totalExpenses = currencyService.convert(
                analyticsService.getMonthlySummary(user.getId()).stream()
                        .map(MonthlySummaryDTO::getExpenses)
                        .reduce(BigDecimal.ZERO, BigDecimal::add),
                "UAH",
                userCurrency
        );

        model.addAttribute("userCurrency", userCurrency);
        model.addAttribute("expenseByCategory", expenseByCategory);
        model.addAttribute("incomeByCategory", incomeByCategory);
        model.addAttribute("monthlySummary", monthlySummary);
        model.addAttribute("totalIncome", totalIncome);
        model.addAttribute("totalExpenses", totalExpenses);

        return "analytics";
    }
}