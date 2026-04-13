package org.example.financeapp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RecurringController {

    @GetMapping("/recurring")
    public String recurring() {
        // In a real scenario, you would pass data from a service to the model
        return "recurring";
    }
}
