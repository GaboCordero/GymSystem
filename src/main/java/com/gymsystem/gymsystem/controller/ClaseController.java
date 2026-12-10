package com.gymsystem.gymsystem.controller;

import com.gymsystem.gymsystem.domain.ClaseGrupal;
import com.gymsystem.gymsystem.service.ClaseGrupalService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/clase")
public class ClaseController {

    private final ClaseGrupalService claseGrupalService;

    @InitBinder("clase")
    public void configurarCampos(WebDataBinder binder) {
        binder.setAllowedFields("idClase", "nombre", "descripcion",
                "fechaHoraInicio", "fechaHoraFin", "cupoMaximo");
    }

    @GetMapping("/listado")
    public String listado(Model model, Authentication authentication) {
        model.addAttribute("clases", claseGrupalService.getClases(authentication.getName()));
        model.addAttribute("ocupacion",
                claseGrupalService.getOcupacion(authentication.getName(), "ADMIN"));
        model.addAttribute("ahora", LocalDateTime.now());
        return "clase/listado";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model, Authentication authentication) {

        if (!model.containsAttribute("clase")) {
            model.addAttribute("clase", new ClaseGrupal());
        }

        model.addAttribute("entrenadores",
                claseGrupalService.getEntrenadoresActivos(authentication.getName()));

        return "clase/modifica";
    }

    @GetMapping("/modificar/{idClase}")
    public String modificar(@PathVariable Integer idClase, Model model,
            Authentication authentication) {

        if (!model.containsAttribute("clase")) {

            ClaseGrupal clase = claseGrupalService.getClase(idClase, authentication.getName());

            if (clase == null) {
                return "redirect:/clase/listado";
            }

            model.addAttribute("clase", clase);
            model.addAttribute("idEntrenador", clase.getEntrenador().getIdUsuario());
        }

        model.addAttribute("entrenadores",
                claseGrupalService.getEntrenadoresActivos(authentication.getName()));

        return "clase/modifica";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("clase") ClaseGrupal clase,
            BindingResult bindingResult,
            @RequestParam(required = false) Integer idEntrenador,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            if (bindingResult.hasErrors()) {
                throw new IllegalArgumentException("Revise los datos ingresados");
            }

            boolean nueva = clase.getIdClase() == null;

            claseGrupalService.guardar(clase, idEntrenador, authentication.getName());

            redirectAttributes.addFlashAttribute("mensaje", nueva
                    ? "Clase registrada correctamente"
                    : "Clase actualizada correctamente");

            return "redirect:/clase/listado";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("clase", clase);
            redirectAttributes.addFlashAttribute("idEntrenador", idEntrenador);

            return clase.getIdClase() == null
                    ? "redirect:/clase/nuevo"
                    : "redirect:/clase/modificar/" + clase.getIdClase();
        }
    }

    @PostMapping("/estado/{idClase}")
    public String cambiarEstado(@PathVariable Integer idClase,
            Authentication authentication, RedirectAttributes redirectAttributes) {

        try {
            claseGrupalService.cambiarEstado(idClase, authentication.getName());
            redirectAttributes.addFlashAttribute("mensaje",
                    "Estado de la clase actualizado correctamente");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/clase/listado";
    }
}
