package com.example.Hotel.controller;

import com.example.Hotel.dto.DashboardStats;
import com.example.Hotel.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class ReportController {

    @Autowired
    private ReportService reportService;
    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        DashboardStats stats = reportService.getDashboardStats();
        model.addAttribute("stats", stats);
        return "reports/dashboard"; // Trả về file dashboard.html
    }
}