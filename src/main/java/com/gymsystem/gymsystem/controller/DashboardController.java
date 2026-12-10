package com.gymsystem.gymsystem.controller;

import com.gymsystem.gymsystem.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/listado")
    public String listado(Model model, Authentication authentication) {

        model.addAllAttributes(
                dashboardService.getDashboard(authentication.getName()));

        return "dashboard/listado";
    }
}
