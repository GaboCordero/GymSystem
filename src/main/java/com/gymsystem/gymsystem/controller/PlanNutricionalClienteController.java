package com.gymsystem.gymsystem.controller;

import com.gymsystem.gymsystem.domain.PlanNutricionalCliente;
import com.gymsystem.gymsystem.service.PlanNutricionalClienteService;
import com.gymsystem.gymsystem.service.PlanNutricionalService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class PlanNutricionalClienteController {

    private final PlanNutricionalClienteService planNutricionalClienteService;
    private final PlanNutricionalService planNutricionalService;

    @GetMapping("/nutricion/asignacion/listado")
    public String listadoAsignaciones(Model model, Principal principal) {
        model.addAttribute("asignaciones",
                planNutricionalClienteService.getAsignaciones(principal.getName()));
        return "nutricion/asignacionListado";
    }

    @GetMapping("/nutricion/asignacion/nuevo")
    public String nuevaAsignacion(
            @RequestParam(name = "idPlanNutricional", required = false) Integer idPlanNutricional,
            Model model, Principal principal) {
        model.addAttribute("clientes",
                planNutricionalClienteService.getClientesDisponibles(principal.getName()));
        model.addAttribute("planesNutricionales",
                planNutricionalService.getPlanesNutricionalesActivos(principal.getName()));
        model.addAttribute("idPlanSeleccionado", idPlanNutricional);
        return "nutricion/asignacionNuevo";
    }

    @PostMapping("/nutricion/asignacion/guardar")
    public String guardarAsignacion(
            @RequestParam(name = "idCliente", required = false) Integer idCliente,
            @RequestParam(name = "idPlanNutricional", required = false) Integer idPlanNutricional,
            @RequestParam(name = "observaciones", required = false) String observaciones,
            Principal principal, Model model, RedirectAttributes redirectAttributes) {
        try {
            planNutricionalClienteService.asignarPlanNutricional(
                    idCliente, idPlanNutricional, observaciones, principal.getName());
            redirectAttributes.addFlashAttribute("mensaje", "Plan nutricional asignado correctamente");
            return "redirect:/nutricion/asignacion/listado";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("clientes",
                    planNutricionalClienteService.getClientesDisponibles(principal.getName()));
            model.addAttribute("planesNutricionales",
                    planNutricionalService.getPlanesNutricionalesActivos(principal.getName()));
            model.addAttribute("idPlanSeleccionado", idPlanNutricional);
            model.addAttribute("error", ex.getMessage());
            return "nutricion/asignacionNuevo";
        }
    }

    @GetMapping("/mi-plan-nutricional")
    public String miPlanNutricional(Model model, Principal principal) {
        PlanNutricionalCliente asignacion
                = planNutricionalClienteService.getPlanActual(principal.getName());
        model.addAttribute("asignacion", asignacion);
        return "nutricion/miPlan";
    }
}
