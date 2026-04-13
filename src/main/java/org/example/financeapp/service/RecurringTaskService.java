package org.example.financeapp.service;

import org.example.financeapp.model.RecurringTask;
import org.example.financeapp.model.Transaction;
import org.example.financeapp.repository.RecurringTaskRepository;
import org.example.financeapp.repository.TransactionRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class RecurringTaskService {

    private final RecurringTaskRepository recurringTaskRepository;
    private final TransactionRepository transactionRepository;

    public RecurringTaskService(RecurringTaskRepository recurringTaskRepository, TransactionRepository transactionRepository) {
        this.recurringTaskRepository = recurringTaskRepository;
        this.transactionRepository = transactionRepository;
    }

    @Scheduled(cron = "0 0 0 * * *") // Runs daily at midnight
    public void processRecurringTasks() {
        LocalDate today = LocalDate.now();
        List<RecurringTask> tasksToRun = recurringTaskRepository.findByNextRunDate(today);

        for (RecurringTask task : tasksToRun) {
            // Create a new transaction from the recurring task
            Transaction transaction = new Transaction();
            transaction.setAmount(task.getAmount());
            transaction.setDate(today);
            transaction.setDescription("Recurring: " + task.getName());
            transaction.setType(task.getType());
            transaction.setCategory(task.getCategory());
            transaction.setUser(task.getUser());
            transactionRepository.save(transaction);

            // Update the next run date
            LocalDate nextRunDate = calculateNextRunDate(today, task.getFrequency());
            task.setNextRunDate(nextRunDate);
            recurringTaskRepository.save(task);
        }
    }

    private LocalDate calculateNextRunDate(LocalDate currentRunDate, RecurringTask.Frequency frequency) {
        return switch (frequency) {
            case MONTHLY -> currentRunDate.plusMonths(1);
            case QUARTERLY -> currentRunDate.plusMonths(3);
            case ANNUALLY -> currentRunDate.plusYears(1);
        };
    }
}
