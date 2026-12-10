package com.gymsystem.gymsystem.controller;

import com.gymsystem.gymsystem.service.NotificacionService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/notificaciones")
@RequiredArgsConstructor
public class NotificacionController {

    private final NotificacionService notificacionService;

    @GetMapping
    public String listarNotificaciones(Model model, Principal principal) {
        model.addAttribute("notificaciones",
                notificacionService.consultarNotificaciones(principal.getName()));
        return "notificaciones/listado";
    }
}
