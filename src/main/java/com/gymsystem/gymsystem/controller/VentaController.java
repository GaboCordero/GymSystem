package com.gymsystem.gymsystem.controller;

import com.gymsystem.gymsystem.domain.DetalleVenta;
import com.gymsystem.gymsystem.domain.Venta;
import com.gymsystem.gymsystem.service.ProductoService;
import com.gymsystem.gymsystem.service.VentaService;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/venta")
@RequiredArgsConstructor
public class VentaController {

    private final VentaService ventaService;
    private final ProductoService productoService;

    @GetMapping("/listado")
    public String listarVentas(Model model, Principal principal) {
        model.addAttribute("ventas", ventaService.obtenerTodas(principal.getName()));
        return "venta/listado";
    }

    @GetMapping("/nuevo")
    public String nuevaVenta(Model model, Principal principal) {

        model.addAttribute("venta", new Venta());

        model.addAttribute("productos",
                productoService.obtenerTodos(principal.getName())
                        .stream()
                        .filter(p -> Boolean.TRUE.equals(p.getActivo()))
                        .toList());

        model.addAttribute("clientes",
                ventaService.obtenerClientesDisponibles(
                        principal.getName()));

        return "venta/modifica";
    }

    @PostMapping("/guardar")
    public String guardarVenta(@ModelAttribute Venta venta,
            @RequestParam(required = false) List<Integer> idProductos,
            @RequestParam(required = false) List<Integer> cantidades,
            Principal principal, RedirectAttributes redirectAttributes) {
        try {
            if (idProductos == null || cantidades == null || idProductos.size() != cantidades.size()) {
                throw new IllegalArgumentException("Agregue al menos un producto a la venta");
            }
            List<DetalleVenta> detalles = new ArrayList<>();
            for (int i = 0; i < idProductos.size(); i++) {
                Integer cantidad = cantidades.get(i);
                if (cantidad == null || cantidad < 0) {
                    throw new IllegalArgumentException("Cantidad no válida");
                }
                if (cantidad > 0) {
                    DetalleVenta detalle = new DetalleVenta();
                    detalle.setId_producto(idProductos.get(i));
                    detalle.setCantidad(cantidad);
                    detalles.add(detalle);
                }
            }
            ventaService.registrarVenta(venta, detalles, principal.getName());
            redirectAttributes.addFlashAttribute("mensaje", "Venta registrada correctamente");
            return "redirect:/venta/listado";
        } catch (IllegalArgumentException | ArithmeticException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/venta/nuevo";
        }
    }
}
