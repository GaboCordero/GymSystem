package com.gymsystem.gymsystem.controller;

import com.gymsystem.gymsystem.domain.ContratacionNutricional;
import com.gymsystem.gymsystem.service.ContratacionNutricionalService;
import com.gymsystem.gymsystem.service.PagoNutricionalService;
import java.security.Principal;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/contratacion-nutricional")
@RequiredArgsConstructor
public class ContratacionNutricionalController {

    private final ContratacionNutricionalService contratacionNutricionalService;
    private final PagoNutricionalService pagoNutricionalService;

    @GetMapping("/listado")
    public String listado(Model model, Principal principal) {
        model.addAttribute("contrataciones",
                contratacionNutricionalService.getContrataciones(principal.getName()));
        return "contratacionNutricional/listado";
    }

    @GetMapping("/nuevo")
    public String nuevo(
            @RequestParam(name = "idCliente", required = false) Integer idCliente,
            Model model, Principal principal) {
        model.addAttribute("clientes",
                contratacionNutricionalService.getClientesActivos(principal.getName()));
        model.addAttribute("planes",
                contratacionNutricionalService.getPlanesActivos(principal.getName()));
        model.addAttribute("idClienteSeleccionado", idCliente);
        model.addAttribute("hoy", LocalDate.now());
        return "contratacionNutricional/nuevo";
    }

    @PostMapping("/guardar")
    public String guardar(
            @RequestParam(name = "idCliente", required = false) Integer idCliente,
            @RequestParam(name = "idPlanNutricional", required = false) Integer idPlanNutricional,
            @RequestParam(name = "fechaInicio", required = false) LocalDate fechaInicio,
            Principal principal, Model model, RedirectAttributes redirectAttributes) {
        try {
            ContratacionNutricional creada = contratacionNutricionalService.crearContratacion(
                    idCliente, idPlanNutricional, fechaInicio, principal.getName());
            redirectAttributes.addFlashAttribute("mensaje",
                    "Contratación nutricional registrada correctamente");
            return "redirect:/contratacion-nutricional/detalle/" + creada.getIdContratacionNutricional();
        } catch (IllegalArgumentException ex) {
            model.addAttribute("clientes",
                    contratacionNutricionalService.getClientesActivos(principal.getName()));
            model.addAttribute("planes",
                    contratacionNutricionalService.getPlanesActivos(principal.getName()));
            model.addAttribute("idClienteSeleccionado", idCliente);
            model.addAttribute("hoy", fechaInicio != null ? fechaInicio : LocalDate.now());
            model.addAttribute("error", ex.getMessage());
            return "contratacionNutricional/nuevo";
        }
    }

    @GetMapping("/detalle/{id}")
    public String detalle(@PathVariable("id") Integer id, Model model,
            Principal principal, RedirectAttributes redirectAttributes) {
        ContratacionNutricional contratacion
                = contratacionNutricionalService.getContratacion(id, principal.getName());
        if (contratacion == null) {
            redirectAttributes.addFlashAttribute("error",
                    "Contratación nutricional no encontrada");
            return "redirect:/contratacion-nutricional/listado";
        }

        model.addAttribute("contratacion", contratacion);
        model.addAttribute("pagos",
                pagoNutricionalService.getPagosPorContratacion(id, principal.getName()));
        model.addAttribute("totalPagado",
                pagoNutricionalService.getTotalPagado(id));
        model.addAttribute("saldo",
                pagoNutricionalService.getSaldoPendiente(contratacion));
        model.addAttribute("metodosPago", PagoNutricionalService.METODOS_PAGO);
        return "contratacionNutricional/detalle";
    }
}
