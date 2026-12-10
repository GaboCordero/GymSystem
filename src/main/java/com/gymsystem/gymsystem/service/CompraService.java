package com.gymsystem.gymsystem.service;

import com.gymsystem.gymsystem.domain.Compra;
import com.gymsystem.gymsystem.domain.DetalleCompra;
import com.gymsystem.gymsystem.domain.Producto;
import com.gymsystem.gymsystem.domain.Proveedor;
import com.gymsystem.gymsystem.domain.Usuario;
import com.gymsystem.gymsystem.repository.CompraRepository;
import com.gymsystem.gymsystem.repository.DetalleCompraRepository;
import com.gymsystem.gymsystem.repository.ProductoRepository;
import com.gymsystem.gymsystem.repository.ProveedorRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompraService {

    private final CompraRepository compraRepository;
    private final DetalleCompraRepository detalleCompraRepository;
    private final ProveedorRepository proveedorRepository;
    private final ProductoRepository productoRepository;
    private final SesionService sesionService;

    @Transactional(readOnly = true)
    public List<Compra> getCompras(String usernameActual) {
        Usuario admin = sesionService.obtenerUsuario(usernameActual, "ADMIN");
        return compraRepository.findByEmpresa_IdEmpresaOrderByFechaCompraDesc(
                admin.getEmpresa().getIdEmpresa());
    }

    @Transactional(readOnly = true)
    public Compra getCompra(Integer idCompra, String usernameActual) {
        Usuario admin = sesionService.obtenerUsuario(usernameActual, "ADMIN");
        Compra compra = compraRepository.findById(idCompra).orElse(null);

        if (compra == null || !sesionService.mismaEmpresa(
                admin, compra.getEmpresa().getIdEmpresa())) {
            return null;
        }

        return compra;
    }

    @Transactional(readOnly = true)
    public List<DetalleCompra> getDetalles(Integer idCompra, String usernameActual) {
        Compra compra = getCompra(idCompra, usernameActual);
        if (compra == null) {
            return List.of();
        }
        return detalleCompraRepository.findByCompra_IdCompraOrderByIdDetalleCompraAsc(idCompra);
    }

    @Transactional(readOnly = true)
    public List<Producto> getProductosDisponibles(String usernameActual) {
        Usuario admin = sesionService.obtenerUsuario(usernameActual, "ADMIN");
        Integer idEmpresa = admin.getEmpresa().getIdEmpresa();
        return productoRepository.findByIdEmpresa(idEmpresa).stream()
                .filter(p -> Boolean.TRUE.equals(p.getActivo()))
                .toList();
    }

    @Transactional
    public Compra registrarCompra(Integer idProveedor, String observaciones,
            List<Integer> idProductos, List<Integer> cantidades, List<BigDecimal> preciosUnitarios,
            String usernameActual) {

        Usuario admin = sesionService.obtenerUsuario(usernameActual, "ADMIN");
        Integer idEmpresa = admin.getEmpresa().getIdEmpresa();

        if (idProveedor == null) {
            throw new IllegalArgumentException("Seleccione un proveedor");
        }

        Proveedor proveedor = proveedorRepository.findById(idProveedor)
                .orElseThrow(() -> new IllegalArgumentException("Proveedor no encontrado"));

        if (!sesionService.mismaEmpresa(admin, proveedor.getEmpresa().getIdEmpresa())) {
            throw new IllegalArgumentException("El proveedor no pertenece a su gimnasio");
        }

        if (!proveedor.isActivo()) {
            throw new IllegalArgumentException("El proveedor seleccionado está inactivo");
        }

        if (observaciones != null && observaciones.length() > 255) {
            throw new IllegalArgumentException("Las observaciones superan la longitud permitida");
        }

        if (idProductos == null || cantidades == null || preciosUnitarios == null
                || idProductos.size() != cantidades.size()
                || idProductos.size() != preciosUnitarios.size()) {
            throw new IllegalArgumentException("Agregue al menos un producto a la compra");
        }

        Compra compra = new Compra();
        compra.setEmpresa(admin.getEmpresa());
        compra.setProveedor(proveedor);
        compra.setUsuarioRegistro(admin);
        compra.setFechaCompra(LocalDateTime.now());
        compra.setObservaciones(observaciones != null && !observaciones.isBlank()
                ? observaciones.trim() : null);
        compra.setTotal(BigDecimal.ZERO);

        Compra compraGuardada = compraRepository.save(compra);

        BigDecimal totalCompra = BigDecimal.ZERO;
        List<DetalleCompra> detallesParaGuardar = new ArrayList<>();

        for (int i = 0; i < idProductos.size(); i++) {
            Integer cantidad = cantidades.get(i);
            if (cantidad == null || cantidad < 0) {
                throw new IllegalArgumentException("Cantidad no válida");
            }
            if (cantidad == 0) {
                continue;
            }

            Integer idProd = idProductos.get(i);
            Producto producto = productoRepository.findParaActualizar(idProd)
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));

            if (!idEmpresa.equals(producto.getIdEmpresa())) {
                throw new IllegalArgumentException("El producto no pertenece a su gimnasio");
            }

            if (!Boolean.TRUE.equals(producto.getActivo())) {
                throw new IllegalArgumentException("El producto no está activo");
            }
            BigDecimal precioUnit = preciosUnitarios.get(i);
            if (precioUnit == null || precioUnit.signum() <= 0 || precioUnit.scale() > 2
                    || precioUnit.compareTo(new BigDecimal("99999999.99")) > 0) {
                throw new IllegalArgumentException("El precio unitario debe ser mayor a cero");
            }

            BigDecimal subtotal = precioUnit.multiply(BigDecimal.valueOf(cantidad));
            totalCompra = totalCompra.add(subtotal);
            if (totalCompra.compareTo(new BigDecimal("99999999.99")) > 0) {
                throw new IllegalArgumentException("El total supera el monto permitido");
            }

            int stockActual = producto.getExistencias() != null ? producto.getExistencias() : 0;
            if (cantidad > Integer.MAX_VALUE - stockActual) {
                throw new IllegalArgumentException("Cantidad no válida");
            }
            producto.setExistencias(stockActual + cantidad);
            productoRepository.save(producto);

            DetalleCompra detalle = new DetalleCompra();
            detalle.setCompra(compraGuardada);
            detalle.setIdProducto(producto.getId_producto());
            detalle.setNombreProducto(producto.getNombre());
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(precioUnit);
            detalle.setSubtotal(subtotal);
            detallesParaGuardar.add(detalle);
        }

        if (detallesParaGuardar.isEmpty()) {
            throw new IllegalArgumentException("Debe indicar cantidad mayor a cero en al menos un producto");
        }

        detalleCompraRepository.saveAll(detallesParaGuardar);
        compraGuardada.setTotal(totalCompra);
        return compraRepository.save(compraGuardada);
    }
}