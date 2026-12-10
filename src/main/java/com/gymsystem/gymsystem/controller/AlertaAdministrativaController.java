package com.gymsystem.gymsystem.controller;

import com.gymsystem.gymsystem.service.AlertaAdministrativaService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/alertas-admin")
@RequiredArgsConstructor
public class AlertaAdministrativaController {

    private final AlertaAdministrativaService alertaAdministrativaService;

    @GetMapping("/listado")
    public String listado(Model model, Principal principal) {
        model.addAttribute("alertas",
                alertaAdministrativaService.generarYConsultarAlertas(principal.getName()));
        model.addAttribute("notificaciones",
                alertaAdministrativaService.getNotificacionesAdmin(principal.getName()));
        return "alertaAdmin/listado";
    }

    @PostMapping("/leer/{id}")
    public String marcarLeida(@PathVariable("id") Integer id, Principal principal,
            RedirectAttributes redirectAttributes) {
        alertaAdministrativaService.marcarLeida(id, principal.getName());
        redirectAttributes.addFlashAttribute("mensaje", "Notificación marcada como leída");
        return "redirect:/alertas-admin/listado";
    }
}
