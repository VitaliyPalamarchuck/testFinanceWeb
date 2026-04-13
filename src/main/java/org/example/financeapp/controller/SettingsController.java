package org.example.financeapp.controller;

import org.example.financeapp.model.Category;
import org.example.financeapp.model.User;
import org.example.financeapp.repository.CategoryRepository;
import org.example.financeapp.repository.UserRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/settings")
public class SettingsController {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public SettingsController(CategoryRepository categoryRepository, UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String settings(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).get();
        model.addAttribute("categories", categoryRepository.findByUserId(user.getId()));
        model.addAttribute("newCategory", new Category());
        return "settings";
    }

    @PostMapping("/categories")
    public String addCategory(Category newCategory, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).get();
        newCategory.setUser(user);
        categoryRepository.save(newCategory);
        return "redirect:/settings";
    }
}
