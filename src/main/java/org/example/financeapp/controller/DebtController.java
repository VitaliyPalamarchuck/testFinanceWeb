package org.example.financeapp.controller;

import org.example.financeapp.model.Debt;
import org.example.financeapp.model.User;
import org.example.financeapp.repository.DebtRepository;
import org.example.financeapp.repository.UserRepository;
import org.example.financeapp.service.DebtService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/debts")
public class DebtController {

    private final DebtRepository debtRepository;
    private final UserRepository userRepository;
    private final DebtService debtService;

    public DebtController(DebtRepository debtRepository, UserRepository userRepository, DebtService debtService) {
        this.debtRepository = debtRepository;
        this.userRepository = userRepository;
        this.debtService = debtService;
    }

    @GetMapping
    public String listDebts(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).get();
        List<Debt> allDebts = debtRepository.findByUserId(user.getId());

        List<Debt> lentDebts = allDebts.stream()
                .filter(d -> d.getType() == Debt.DebtType.LENT && !d.isSettled())
                .collect(Collectors.toList());
        List<Debt> borrowedDebts = allDebts.stream()
                .filter(d -> d.getType() == Debt.DebtType.BORROWED && !d.isSettled())
                .collect(Collectors.toList());

        model.addAttribute("lentDebts", lentDebts);
        model.addAttribute("borrowedDebts", borrowedDebts);
        model.addAttribute("newDebt", new Debt());
        return "debts";
    }

    @PostMapping
    public String addDebt(@ModelAttribute Debt debt, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).get();
        debt.setUser(user);
        debtRepository.save(debt);
        return "redirect:/debts";
    }

    @PostMapping("/settle/{id}")
    public String settleDebt(@PathVariable("id") Long id) {
        debtService.settleDebt(id);
        return "redirect:/debts";
    }
}
