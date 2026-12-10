package com.gymsystem.gymsystem.controller;

import com.gymsystem.gymsystem.domain.Asistencia;
import com.gymsystem.gymsystem.domain.Pago;
import com.gymsystem.gymsystem.service.HistorialService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HistorialController {

    private final HistorialService historialService;

    @GetMapping("/mi-historial")
    public String listado(Model model, Authentication authentication) {

        String username = authentication.getName();

        List<Pago> pagos = historialService.getPagos(username);

        List<Asistencia> asistencias
                = historialService.getAsistencias(username);

        model.addAttribute("pagos", pagos);
        model.addAttribute("asistencias", asistencias);

        model.addAttribute("totalPagado",
                historialService.getTotalPagado(pagos));

        model.addAttribute("totalAsistencias", asistencias.size());

        return "historial/listado";
    }
}
