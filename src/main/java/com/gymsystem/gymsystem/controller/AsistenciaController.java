package com.gymsystem.gymsystem.controller;

import com.gymsystem.gymsystem.service.AsistenciaService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/asistencia")
public class AsistenciaController {

    private final AsistenciaService asistenciaService;

    @GetMapping("/listado")
    public String listado(Model model,
            Authentication authentication) {

        model.addAttribute("asistencias",
                asistenciaService.getAsistencias(
                        authentication.getName()));

        model.addAttribute("clientes",
                asistenciaService.getClientesActivos(
                        authentication.getName()));

        return "asistencia/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam Integer idCliente,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            asistenciaService.registrarAsistencia(
                    idCliente, authentication.getName());

            redirectAttributes.addFlashAttribute("mensaje",
                    "Asistencia registrada correctamente");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error",
                    e.getMessage());
        }

        return "redirect:/asistencia/listado";
    }
}
