package com.example.examsystem.controller;

import com.example.examsystem.model.Role;
import com.example.examsystem.model.User;
import com.example.examsystem.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final UserService userService;

    public DashboardController(UserService userService) {
        this.userService = userService;
    }

    /** Sends the logged-in user to their role-specific dashboard. */
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal org.springframework.security.core.userdetails.User principal) {
        User user = userService.getByEmail(principal.getUsername());
        if (user.getRole() == Role.ADMIN) return "redirect:/admin/dashboard";
        if (user.getRole() == Role.TEACHER) return "redirect:/teacher/dashboard";
        return "redirect:/student/dashboard";
    }
}
