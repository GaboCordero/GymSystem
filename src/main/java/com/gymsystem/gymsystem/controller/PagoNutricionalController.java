package com.gymsystem.gymsystem.controller;

import com.gymsystem.gymsystem.service.PagoNutricionalService;
import java.math.BigDecimal;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/pago-nutricional")
@RequiredArgsConstructor
public class PagoNutricionalController {

    private final PagoNutricionalService pagoNutricionalService;

    @GetMapping("/listado")
    public String listado(Model model, Principal principal) {
        model.addAttribute("pagos", pagoNutricionalService.getPagos(principal.getName()));
        return "pagoNutricional/listado";
    }

    @PostMapping("/guardar")
    public String guardar(
            @RequestParam(name = "idContratacion", required = false) Integer idContratacion,
            @RequestParam(name = "monto", required = false) BigDecimal monto,
            @RequestParam(name = "metodoPago", required = false) String metodoPago,
            @RequestParam(name = "referencia", required = false) String referencia,
            Principal principal, RedirectAttributes redirectAttributes) {
        try {
            pagoNutricionalService.registrarPago(
                    idContratacion, monto, metodoPago, referencia, principal.getName());
            redirectAttributes.addFlashAttribute("mensaje", "Pago registrado correctamente");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/contratacion-nutricional/detalle/" + idContratacion;
    }
}
