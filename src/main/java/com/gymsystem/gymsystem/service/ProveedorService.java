package com.gymsystem.gymsystem.service;

import com.gymsystem.gymsystem.domain.Proveedor;
import com.gymsystem.gymsystem.domain.Usuario;
import com.gymsystem.gymsystem.repository.ProveedorRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProveedorService {

    private final ProveedorRepository proveedorRepository;
    private final SesionService sesionService;

    @Transactional(readOnly = true)
    public List<Proveedor> getProveedores(String usernameActual) {
        Usuario admin = sesionService.obtenerUsuario(usernameActual, "ADMIN");
        return proveedorRepository.findByEmpresa_IdEmpresaOrderByNombreAsc(
                admin.getEmpresa().getIdEmpresa());
    }

    @Transactional(readOnly = true)
    public List<Proveedor> getProveedoresActivos(String usernameActual) {
        Usuario admin = sesionService.obtenerUsuario(usernameActual, "ADMIN");
        return proveedorRepository.findByEmpresa_IdEmpresaAndActivoTrueOrderByNombreAsc(
                admin.getEmpresa().getIdEmpresa());
    }

    @Transactional(readOnly = true)
    public Proveedor getProveedor(Integer idProveedor, String usernameActual) {
        Usuario admin = sesionService.obtenerUsuario(usernameActual, "ADMIN");
        Proveedor proveedor = proveedorRepository.findById(idProveedor).orElse(null);

        if (proveedor == null || !sesionService.mismaEmpresa(
                admin, proveedor.getEmpresa().getIdEmpresa())) {
            return null;
        }

        return proveedor;
    }

    @Transactional
    public Proveedor guardar(Proveedor datos, String usernameActual) {
        Usuario admin = sesionService.obtenerUsuario(usernameActual, "ADMIN");
        Integer idEmpresa = admin.getEmpresa().getIdEmpresa();

        validarDatos(datos);

        Proveedor proveedor;
        if (datos.getIdProveedor() == null) {
            proveedor = new Proveedor();
            proveedor.setEmpresa(admin.getEmpresa());
            proveedor.setActivo(true);
        } else {
            proveedor = proveedorRepository.findById(datos.getIdProveedor())
                    .orElseThrow(() -> new IllegalArgumentException("Proveedor no encontrado"));

            if (!sesionService.mismaEmpresa(admin, proveedor.getEmpresa().getIdEmpresa())) {
                throw new IllegalArgumentException("El proveedor no pertenece a su gimnasio");
            }
        }

        String nombre = datos.getNombre().trim();
        Proveedor repetido = proveedorRepository.findByEmpresa_IdEmpresaAndNombre(idEmpresa, nombre);
        if (repetido != null && !repetido.getIdProveedor().equals(proveedor.getIdProveedor())) {
            throw new IllegalArgumentException("Ya existe un proveedor con ese nombre");
        }

        proveedor.setNombre(nombre);
        proveedor.setContacto(datos.getContacto());
        proveedor.setTelefono(datos.getTelefono());
        proveedor.setCorreo(datos.getCorreo());
        proveedor.setDireccion(datos.getDireccion());

        return proveedorRepository.save(proveedor);
    }

    @Transactional
    public void cambiarEstado(Integer idProveedor, String usernameActual) {
        Proveedor proveedor = getProveedor(idProveedor, usernameActual);
        if (proveedor == null) {
            throw new IllegalArgumentException("Proveedor no encontrado");
        }
        proveedor.setActivo(!proveedor.isActivo());
        proveedorRepository.save(proveedor);
    }

    private void validarDatos(Proveedor proveedor) {
        if (proveedor.getNombre() == null || proveedor.getNombre().isBlank()) {
            throw new IllegalArgumentException("Complete los campos obligatorios");
        }

        if (proveedor.getNombre().trim().length() > 100
                || (proveedor.getContacto() != null && proveedor.getContacto().length() > 100)
                || (proveedor.getTelefono() != null && proveedor.getTelefono().length() > 25)
                || (proveedor.getCorreo() != null && proveedor.getCorreo().length() > 100)
                || (proveedor.getDireccion() != null && proveedor.getDireccion().length() > 200)) {
            throw new IllegalArgumentException("Uno o más campos superan la longitud permitida");
        }
    }
}