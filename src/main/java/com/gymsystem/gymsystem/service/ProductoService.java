package com.gymsystem.gymsystem.service;

import com.gymsystem.gymsystem.domain.Producto;
import com.gymsystem.gymsystem.domain.Usuario;
import com.gymsystem.gymsystem.repository.ProductoRepository;
import com.gymsystem.gymsystem.repository.EmpresaRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final EmpresaRepository empresaRepository;
    private final SesionService sesionService;
    private final FirebaseStorageService firebaseStorageService;

    @Transactional(readOnly = true)
    public List<Producto> obtenerTodos(String username) {

        Usuario usuario = sesionService.obtenerUsuarioComercial(username);

        return sesionService.esSuperAdmin(usuario)
                ? productoRepository.findAll()
                : productoRepository.findByIdEmpresa(
                        usuario.getEmpresa().getIdEmpresa());
    }

    @Transactional(readOnly = true)
    public Producto obtenerPorId(Integer id, String username) {

        Usuario usuario = sesionService.obtenerUsuarioComercial(username);
        Producto producto = productoRepository.findById(id).orElse(null);

        return producto != null
                && (sesionService.esSuperAdmin(usuario)
                || sesionService.mismaEmpresa(
                        usuario, producto.getIdEmpresa()))
                ? producto : null;
    }

    @Transactional
    public Producto guardar(Producto datos,
            MultipartFile imagen, String username) {

        Usuario usuario = sesionService.obtenerUsuarioComercial(username);

        if (datos.getNombre() == null
                || datos.getNombre().isBlank()
                || datos.getNombre().trim().length() > 100
                || (datos.getDescripcion() != null
                && datos.getDescripcion().length() > 255)
                || datos.getPrecio() == null
                || datos.getPrecio().signum() < 0
                || datos.getPrecio().scale() > 2
                || datos.getPrecio().compareTo(
                        new BigDecimal("99999999.99")) > 0
                || datos.getExistencias() == null
                || datos.getExistencias() < 0) {

            throw new IllegalArgumentException(
                    "Datos del producto no válidos");
        }

        Producto producto = new Producto();

        if (datos.getId_producto() != null) {

            producto = productoRepository
                    .findParaActualizar(datos.getId_producto())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Producto no encontrado"));

            if (!sesionService.esSuperAdmin(usuario)
                    && !sesionService.mismaEmpresa(
                            usuario, producto.getIdEmpresa())) {

                throw new IllegalArgumentException(
                        "Producto no encontrado");
            }

        } else {

            Integer idEmpresa = sesionService.esSuperAdmin(usuario)
                    ? datos.getIdEmpresa()
                    : usuario.getEmpresa().getIdEmpresa();

            if (idEmpresa == null
                    || !empresaRepository
                            .existsByIdEmpresaAndActivoTrue(idEmpresa)) {

                throw new IllegalArgumentException(
                        "Seleccione una empresa activa");
            }

            producto.setIdEmpresa(idEmpresa);
        }

        producto.setNombre(datos.getNombre().trim());
        producto.setDescripcion(datos.getDescripcion());
        producto.setPrecio(datos.getPrecio());
        producto.setExistencias(datos.getExistencias());
        producto.setActivo(Boolean.TRUE.equals(datos.getActivo()));

        // Almacenar imagen en Firebase
        if (imagen != null && !imagen.isEmpty()) {

            String rutaImagen = firebaseStorageService.subirImagen(
                    imagen, producto.getIdEmpresa());

            producto.setRutaImagen(rutaImagen);
        }

        return productoRepository.save(producto);
    }

    @Transactional
    public void cambiarEstado(Integer id, String username) {

        Usuario usuario = sesionService.obtenerUsuarioComercial(username);

        Producto producto = productoRepository
                .findParaActualizar(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Producto no encontrado"));

        if (!sesionService.esSuperAdmin(usuario)
                && !sesionService.mismaEmpresa(
                        usuario, producto.getIdEmpresa())) {

            throw new IllegalArgumentException(
                    "Producto no encontrado");
        }

        producto.setActivo(!producto.getActivo());

        productoRepository.save(producto);
    }
}
