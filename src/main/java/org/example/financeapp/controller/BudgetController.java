package org.example.financeapp.controller;

import org.example.financeapp.model.Budget;
import org.example.financeapp.model.Category;
import org.example.financeapp.model.Transaction;
import org.example.financeapp.model.User;
import org.example.financeapp.repository.BudgetRepository;
import org.example.financeapp.repository.CategoryRepository;
import org.example.financeapp.repository.TransactionRepository;
import org.example.financeapp.repository.UserRepository;
import org.example.financeapp.service.CurrencyService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class BudgetController {

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final CurrencyService currencyService;

    public BudgetController(BudgetRepository budgetRepository,
                            CategoryRepository categoryRepository,
                            TransactionRepository transactionRepository,
                            UserRepository userRepository,
                            CurrencyService currencyService) {
        this.budgetRepository = budgetRepository;
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.currencyService = currencyService;
    }

    @GetMapping("/budgets")
    public String budgets(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();

        String userCurrency = user.getCurrency() == null ? "UAH" : user.getCurrency();
        List<Category> categories = categoryRepository.findByUserId(user.getId());
        List<Budget> budgets = budgetRepository.findByUserId(user.getId());

        model.addAttribute("categories", categories);
        model.addAttribute("budgets", budgets);
        model.addAttribute("userCurrency", userCurrency);
        model.addAttribute("currentMonth", LocalDate.now().getMonthValue());
        model.addAttribute("currentYear", LocalDate.now().getYear());
        model.addAttribute("newBudget", new Budget());

        return "budgets";
    }

    @PostMapping("/budgets")
    public String addBudget(@ModelAttribute Budget newBudget,
                            @RequestParam("currency") String currency,
                            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();

        if (newBudget.getCategory() != null && newBudget.getCategory().getId() != null) {
            Category category = categoryRepository.findById(newBudget.getCategory().getId()).orElseThrow();
            newBudget.setCategory(category);
        }

        BigDecimal limitInUah = currencyService.convert(newBudget.getLimitAmount(), currency, "UAH");
        newBudget.setLimitAmount(limitInUah);
        newBudget.setUser(user);

        budgetRepository.save(newBudget);
        return "redirect:/budgets";
    }

    public BigDecimal getSpentForBudget(Budget budget) {
        List<Transaction> transactions = transactionRepository.findByUserId(budget.getUser().getId());

        return transactions.stream()
                .filter(t -> t.getType() == Transaction.TransactionType.EXPENSE)
                .filter(t -> t.getCategory().getId().equals(budget.getCategory().getId()))
                .filter(t -> t.getDate().getMonthValue() == budget.getMonth())
                .filter(t -> t.getDate().getYear() == budget.getYear())
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getRemainingForBudget(Budget budget) {
        BigDecimal spent = getSpentForBudget(budget);
        return budget.getLimitAmount().subtract(spent);
    }
}
