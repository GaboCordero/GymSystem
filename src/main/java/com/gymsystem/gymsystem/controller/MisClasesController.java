package com.gymsystem.gymsystem.controller;

import com.gymsystem.gymsystem.domain.ClaseGrupal;
import com.gymsystem.gymsystem.service.ClaseGrupalService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/mis-clases")
public class MisClasesController {

    private final ClaseGrupalService claseGrupalService;

    @GetMapping
    public String listado(Model model, Authentication authentication) {
        model.addAttribute("clases", claseGrupalService.getMisClases(authentication.getName()));
        model.addAttribute("ocupacion",
                claseGrupalService.getOcupacion(authentication.getName(), "ENTRENADOR"));
        model.addAttribute("ahora", LocalDateTime.now());
        return "clase/mis-clases";
    }

    @GetMapping("/{idClase}/participantes")
    public String participantes(@PathVariable Integer idClase, Model model,
            Authentication authentication, RedirectAttributes redirectAttributes) {

        ClaseGrupal clase = claseGrupalService.getClaseDelEntrenador(
                idClase, authentication.getName());

        if (clase == null) {
            redirectAttributes.addFlashAttribute("error", "Clase no encontrada");
            return "redirect:/mis-clases";
        }

        model.addAttribute("clase", clase);
        model.addAttribute("participantes",
                claseGrupalService.getParticipantes(idClase, authentication.getName()));

        return "clase/participantes";
    }
}
