package com.gymsystem.gymsystem.controller;

import com.gymsystem.gymsystem.domain.Producto;
import com.gymsystem.gymsystem.service.ProductoService;
import com.gymsystem.gymsystem.service.FirebaseStorageService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/producto")
public class ProductoController {

    private final ProductoService productoService;
    private final FirebaseStorageService firebaseStorageService;

    @InitBinder
    public void configurarCampos(WebDataBinder binder) {

        binder.setAllowedFields(
                "id_producto",
                "idEmpresa",
                "nombre",
                "descripcion",
                "precio",
                "existencias",
                "activo");
    }

    @GetMapping("/listado")
    public String listarProductos(Model model, Principal principal) {

        model.addAttribute("productos",
                productoService.obtenerTodos(principal.getName()));

        return "producto/listado";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        model.addAttribute("producto", new Producto());

        return "producto/modifica";
    }

    @GetMapping("/modificar/{id}")
    public String modificar(@PathVariable Integer id,
            Model model, Principal principal) {

        Producto producto = productoService.obtenerPorId(
                id, principal.getName());

        if (producto == null) {
            return "redirect:/producto/listado";
        }

        model.addAttribute("producto", producto);

        return "producto/modifica";
    }

    @PostMapping("/guardar")
    public String guardarProducto(
            @ModelAttribute Producto producto,
            @RequestParam(value = "imagenFile", required = false) MultipartFile imagenFile,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            productoService.guardar(
                    producto, imagenFile, principal.getName());

            redirectAttributes.addFlashAttribute(
                    "mensaje", "Producto guardado correctamente");

            return "redirect:/producto/listado";

        } catch (IllegalArgumentException ex) {

            Producto anterior = producto.getId_producto() == null
                    ? null
                    : productoService.obtenerPorId(
                            producto.getId_producto(),
                            principal.getName());

            producto.setRutaImagen(
                    anterior == null ? null : anterior.getRutaImagen());

            model.addAttribute("error", ex.getMessage());

            return "producto/modifica";
        }
    }

    @GetMapping("/imagen/{id}")
    public ResponseEntity<byte[]> imagen(
            @PathVariable Integer id, Principal principal) {

        Producto producto = productoService.obtenerPorId(
                id, principal.getName());

        if (producto == null || producto.getRutaImagen() == null) {

            return ResponseEntity.notFound().build();
        }

        try {

            FirebaseStorageService.Imagen imagen
                    = firebaseStorageService.obtenerImagen(
                            producto.getRutaImagen(),
                            producto.getIdEmpresa());

            return ResponseEntity.ok()
                    .cacheControl(CacheControl.noStore())
                    .header("X-Content-Type-Options", "nosniff")
                    .contentType(
                            MediaType.parseMediaType(imagen.tipo()))
                    .body(imagen.contenido());

        } catch (IllegalArgumentException ex) {

            return ResponseEntity.notFound().build();
        }
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String imagenDemasiadoGrande(
            RedirectAttributes redirectAttributes) {

        redirectAttributes.addFlashAttribute(
                "error", "La imagen no puede superar los 5 MB");

        return "redirect:/producto/listado";
    }

    @PostMapping("/estado/{id}")
    public String cambiarEstado(@PathVariable Integer id,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {

            productoService.cambiarEstado(id, principal.getName());

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "error", ex.getMessage());
        }

        return "redirect:/producto/listado";
    }
}
