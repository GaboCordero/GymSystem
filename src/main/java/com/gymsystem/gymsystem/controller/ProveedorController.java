package com.gymsystem.gymsystem.controller;

import com.gymsystem.gymsystem.domain.Proveedor;
import com.gymsystem.gymsystem.service.ProveedorService;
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
@RequestMapping("/proveedor")
@RequiredArgsConstructor
public class ProveedorController {

    private final ProveedorService proveedorService;

    @GetMapping("/listado")
    public String listado(Model model, Principal principal) {
        model.addAttribute("proveedores", proveedorService.getProveedores(principal.getName()));
        return "proveedor/listado";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("proveedor", new Proveedor());
        return "proveedor/modifica";
    }

    @GetMapping("/modificar/{id}")
    public String modificar(@PathVariable("id") Integer id, Model model,
            Principal principal, RedirectAttributes redirectAttributes) {
        Proveedor proveedor = proveedorService.getProveedor(id, principal.getName());
        if (proveedor == null) {
            redirectAttributes.addFlashAttribute("error", "Proveedor no encontrado");
            return "redirect:/proveedor/listado";
        }
        model.addAttribute("proveedor", proveedor);
        return "proveedor/modifica";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Proveedor proveedor, Principal principal,
            Model model, RedirectAttributes redirectAttributes) {
        try {
            proveedorService.guardar(proveedor, principal.getName());
            redirectAttributes.addFlashAttribute("mensaje", "Proveedor guardado correctamente");
            return "redirect:/proveedor/listado";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("proveedor", proveedor);
            model.addAttribute("error", ex.getMessage());
            return "proveedor/modifica";
        }
    }

    @PostMapping("/estado/{id}")
    public String cambiarEstado(@PathVariable("id") Integer id, Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            proveedorService.cambiarEstado(id, principal.getName());
            redirectAttributes.addFlashAttribute("mensaje", "Estado del proveedor actualizado");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/proveedor/listado";
    }
}
