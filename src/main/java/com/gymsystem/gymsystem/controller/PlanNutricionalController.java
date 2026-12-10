package com.gymsystem.gymsystem.controller;

import com.gymsystem.gymsystem.domain.PlanNutricional;
import com.gymsystem.gymsystem.service.PlanNutricionalService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/nutricion")
@RequiredArgsConstructor
public class PlanNutricionalController {

    private final PlanNutricionalService planNutricionalService;

    @GetMapping("/listado")
    public String listado(Model model, Principal principal) {
        model.addAttribute("planesNutricionales",
                planNutricionalService.getPlanesNutricionales(principal.getName()));
        return "nutricion/listado";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("planNutricional", new PlanNutricional());
        return "nutricion/modifica";
    }

    @GetMapping("/modificar/{id}")
    public String modificar(@PathVariable("id") Integer id, Model model,
            Principal principal, RedirectAttributes redirectAttributes) {
        PlanNutricional plan = planNutricionalService.getPlanNutricional(id, principal.getName());
        if (plan == null) {
            redirectAttributes.addFlashAttribute("error", "Plan nutricional no encontrado");
            return "redirect:/nutricion/listado";
        }
        model.addAttribute("planNutricional", plan);
        return "nutricion/modifica";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute PlanNutricional planNutricional,
            Principal principal, Model model, RedirectAttributes redirectAttributes) {
        try {
            planNutricionalService.guardar(planNutricional, principal.getName());
            redirectAttributes.addFlashAttribute("mensaje", "Plan nutricional guardado correctamente");
            return "redirect:/nutricion/listado";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("planNutricional", planNutricional);
            model.addAttribute("error", ex.getMessage());
            return "nutricion/modifica";
        }
    }

    @PostMapping("/estado/{id}")
    public String cambiarEstado(@PathVariable("id") Integer id, Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            planNutricionalService.cambiarEstado(id, principal.getName());
            redirectAttributes.addFlashAttribute("mensaje", "Estado del plan nutricional actualizado");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/nutricion/listado";
    }
}
