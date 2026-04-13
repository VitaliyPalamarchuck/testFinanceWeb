package org.example.financeapp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AnalyticsController {

    @GetMapping("/analytics")
    public String analytics() {
        // In a real scenario, you would pass data from a service to the model
        // model.addAttribute("chartData", analyticsService.getChartData());
        return "analytics";
    }
}
