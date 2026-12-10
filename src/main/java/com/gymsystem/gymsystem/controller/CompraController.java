package com.gymsystem.gymsystem.controller;

import com.gymsystem.gymsystem.domain.Compra;
import com.gymsystem.gymsystem.service.CompraService;
import com.gymsystem.gymsystem.service.ProveedorService;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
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
@RequestMapping("/compra")
@RequiredArgsConstructor
public class CompraController {

    private final CompraService compraService;
    private final ProveedorService proveedorService;

    @GetMapping("/listado")
    public String listado(Model model, Principal principal) {
        model.addAttribute("compras", compraService.getCompras(principal.getName()));
        return "compra/listado";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model, Principal principal) {
        model.addAttribute("proveedores", proveedorService.getProveedoresActivos(principal.getName()));
        model.addAttribute("productos", compraService.getProductosDisponibles(principal.getName()));
        return "compra/nuevo";
    }

    @PostMapping("/guardar")
    public String guardar(
            @RequestParam(name = "idProveedor", required = false) Integer idProveedor,
            @RequestParam(name = "observaciones", required = false) String observaciones,
            @RequestParam(name = "idProductos", required = false) List<Integer> idProductos,
            @RequestParam(name = "cantidades", required = false) List<Integer> cantidades,
            @RequestParam(name = "preciosUnitarios", required = false) List<BigDecimal> preciosUnitarios,
            Principal principal, Model model, RedirectAttributes redirectAttributes) {
        try {
            Compra creada = compraService.registrarCompra(
                    idProveedor, observaciones, idProductos, cantidades, preciosUnitarios,
                    principal.getName());
            redirectAttributes.addFlashAttribute("mensaje", "Compra registrada correctamente");
            return "redirect:/compra/detalle/" + creada.getIdCompra();
        } catch (IllegalArgumentException ex) {
            model.addAttribute("proveedores",
                    proveedorService.getProveedoresActivos(principal.getName()));
            model.addAttribute("productos",
                    compraService.getProductosDisponibles(principal.getName()));
            model.addAttribute("error", ex.getMessage());
            return "compra/nuevo";
        }
    }

    @GetMapping("/detalle/{id}")
    public String detalle(@PathVariable("id") Integer id, Model model,
            Principal principal, RedirectAttributes redirectAttributes) {
        Compra compra = compraService.getCompra(id, principal.getName());
        if (compra == null) {
            redirectAttributes.addFlashAttribute("error", "Compra no encontrada");
            return "redirect:/compra/listado";
        }
        model.addAttribute("compra", compra);
        model.addAttribute("detalles", compraService.getDetalles(id, principal.getName()));
        return "compra/detalle";
    }
}
