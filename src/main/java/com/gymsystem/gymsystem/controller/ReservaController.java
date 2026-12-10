package com.gymsystem.gymsystem.controller;

import com.gymsystem.gymsystem.service.ClaseGrupalService;
import com.gymsystem.gymsystem.service.ReservaClaseService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ReservaController {

    private final ReservaClaseService reservaClaseService;
    private final ClaseGrupalService claseGrupalService;

    @GetMapping("/clases-disponibles")
    public String disponibles(Model model, Authentication authentication) {
        model.addAttribute("clases",
                reservaClaseService.getClasesDisponibles(authentication.getName()));
        model.addAttribute("ocupacion",
                claseGrupalService.getOcupacion(authentication.getName(), "CLIENTE"));
        model.addAttribute("reservadas",
                reservaClaseService.getIdsClasesReservadas(authentication.getName()));
        return "reserva/disponibles";
    }

    @GetMapping("/mis-reservas")
    public String misReservas(Model model, Authentication authentication) {
        model.addAttribute("reservas",
                reservaClaseService.getMisReservas(authentication.getName()));
        model.addAttribute("ahora", LocalDateTime.now());
        return "reserva/mis-reservas";
    }

    @PostMapping("/reserva/reservar")
    public String reservar(@RequestParam(required = false) Integer idClase,
            Authentication authentication, RedirectAttributes redirectAttributes) {

        try {
            reservaClaseService.reservar(idClase, authentication.getName());
            redirectAttributes.addFlashAttribute("mensaje", "Reserva realizada correctamente");
            return "redirect:/mis-reservas";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/clases-disponibles";
        }
    }

    @PostMapping("/reserva/cancelar")
    public String cancelar(@RequestParam(required = false) Integer idReserva,
            Authentication authentication, RedirectAttributes redirectAttributes) {

        try {
            reservaClaseService.cancelar(idReserva, authentication.getName());
            redirectAttributes.addFlashAttribute("mensaje", "Reserva cancelada correctamente");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/mis-reservas";
    }
}
