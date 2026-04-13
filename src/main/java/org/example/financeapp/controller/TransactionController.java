package org.example.financeapp.controller;

import org.example.financeapp.model.Category;
import org.example.financeapp.model.Transaction;
import org.example.financeapp.model.User;
import org.example.financeapp.repository.CategoryRepository;
import org.example.financeapp.repository.TransactionRepository;
import org.example.financeapp.repository.UserRepository;
import org.example.financeapp.service.FinanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final FinanceService financeService;

    public TransactionController(TransactionRepository transactionRepository, CategoryRepository categoryRepository, UserRepository userRepository, FinanceService financeService) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.financeService = financeService;
    }

    @GetMapping
    public String listTransactions(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).get();
        List<Transaction> transactions = transactionRepository.findByUserId(user.getId());
        List<Category> categories = categoryRepository.findByUserId(user.getId());
        model.addAttribute("transactions", transactions);
        model.addAttribute("categories", categories);
        model.addAttribute("newTransaction", new Transaction());
        return "transactions";
    }

    @PostMapping
    public String addTransaction(@ModelAttribute Transaction transaction, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).get();
        transaction.setUser(user);
        transactionRepository.save(transaction);
        return "redirect:/transactions";
    }

    @PostMapping("/check-budget")
    @ResponseBody
    public ResponseEntity<?> checkBudget(@RequestBody Transaction transaction, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).get();
        transaction.setUser(user);
        // The category might only be an ID, so we need to fetch the full object
        Category category = categoryRepository.findById(transaction.getCategory().getId()).orElse(null);
        if (category == null) {
            return ResponseEntity.badRequest().body("Invalid Category");
        }
        transaction.setCategory(category);

        boolean exceeded = financeService.isBudgetExceeded(transaction);
        return ResponseEntity.ok().body(java.util.Map.of("exceeded", exceeded));
    }
}
