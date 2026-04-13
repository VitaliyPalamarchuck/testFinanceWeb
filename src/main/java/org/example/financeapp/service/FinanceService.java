package org.example.financeapp.service;

import org.example.financeapp.model.Budget;
import org.example.financeapp.model.Transaction;
import org.example.financeapp.model.dto.BudgetStatusDTO;
import org.example.financeapp.repository.BudgetRepository;
import org.example.financeapp.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class FinanceService {

    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;

    public FinanceService(TransactionRepository transactionRepository, BudgetRepository budgetRepository) {
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
    }

    public BigDecimal calculateTotalBalance(Long userId) {
        List<Transaction> transactions = transactionRepository.findByUserId(userId);
        BigDecimal total = BigDecimal.ZERO;
        for (Transaction transaction : transactions) {
            if (transaction.getType() == Transaction.TransactionType.INCOME) {
                total = total.add(transaction.getAmount());
            } else {
                total = total.subtract(transaction.getAmount());
            }
        }
        return total;
    }

    public BigDecimal calculateTotalIncome(Long userId) {
        List<Transaction> transactions = transactionRepository.findByUserId(userId);
        BigDecimal total = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            if (transaction.getType() == Transaction.TransactionType.INCOME) {
                total = total.add(transaction.getAmount());
            }
        }
        return total;
    }

    public BigDecimal calculateTotalExpenses(Long userId) {
        List<Transaction> transactions = transactionRepository.findByUserId(userId);
        BigDecimal total = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            if (transaction.getType() == Transaction.TransactionType.EXPENSE) {
                total = total.add(transaction.getAmount());
            }
        }
        return total;
    }

    public List<BudgetStatusDTO> getBudgetStatus(Long userId) {
        LocalDate today = LocalDate.now();
        List<Budget> budgets = budgetRepository.findByUserId(userId).stream()
                .filter(b -> b.getYear() == today.getYear() && b.getMonth() == today.getMonthValue())
                .toList();

        return budgets.stream().map(budget -> {
            List<Transaction> monthTransactions = transactionRepository.findByUserId(userId).stream()
                    .filter(t -> t.getCategory().equals(budget.getCategory()) &&
                                 t.getDate().getMonthValue() == today.getMonthValue() &&
                                 t.getDate().getYear() == today.getYear() &&
                                 t.getType() == Transaction.TransactionType.EXPENSE)
                    .toList();

            BigDecimal currentSpending = monthTransactions.stream()
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            int usagePercentage = 0;
            if (budget.getLimitAmount().compareTo(BigDecimal.ZERO) > 0) {
                usagePercentage = currentSpending.multiply(BigDecimal.valueOf(100))
                        .divide(budget.getLimitAmount(), 0, RoundingMode.HALF_UP).intValue();
            }

            String statusColor;
            if (usagePercentage > 99) {
                statusColor = "danger";
            } else if (usagePercentage > 74) {
                statusColor = "warning";
            } else {
                statusColor = "success";
            }

            return new BudgetStatusDTO(
                    budget.getCategory().getName(),
                    budget.getLimitAmount(),
                    currentSpending,
                    usagePercentage,
                    statusColor
            );
        }).collect(Collectors.toList());
    }

    public boolean isBudgetExceeded(Transaction transaction) {
        if (transaction.getType() == Transaction.TransactionType.EXPENSE) {
            LocalDate date = transaction.getDate();
            Optional<Budget> budgetOpt = budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(
                    transaction.getUser().getId(),
                    transaction.getCategory().getId(),
                    date.getMonthValue(),
                    date.getYear()
            );

            if (budgetOpt.isPresent()) {
                Budget budget = budgetOpt.get();
                List<Transaction> monthTransactions = transactionRepository.findByUserId(transaction.getUser().getId())
                        .stream()
                        .filter(t -> t.getCategory().equals(transaction.getCategory()) &&
                                     t.getDate().getMonthValue() == date.getMonthValue() &&
                                     t.getDate().getYear() == date.getYear() &&
                                     t.getType() == Transaction.TransactionType.EXPENSE)
                        .toList();

                BigDecimal currentSpending = monthTransactions.stream()
                        .map(Transaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                return currentSpending.add(transaction.getAmount()).compareTo(budget.getLimitAmount()) > 0;
            }
        }
        return false;
    }
}
