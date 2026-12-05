package com.example.Hotel.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/admin")
    public String redirectToBookingHome() {
        return "redirect:/admin/dashboard";
    }
}