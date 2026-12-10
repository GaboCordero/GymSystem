package com.gymsystem.gymsystem.service;

import com.gymsystem.gymsystem.domain.*;
import com.gymsystem.gymsystem.repository.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Comparator;

@Service
@RequiredArgsConstructor
public class VentaService {

    private final VentaRepository ventaRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final ProductoRepository productoRepository;
    private final EmpresaRepository empresaRepository;
    private final ClienteRepository clienteRepository;
    private final SesionService sesionService;

    @Transactional(readOnly = true)
    public List<Venta> obtenerTodas(String username) {

        Usuario usuario = sesionService.obtenerUsuarioComercial(username);

        List<Venta> ventas = sesionService.esSuperAdmin(usuario)
                ? ventaRepository.findAll()
                : ventaRepository.findVentasEmpresa(
                        usuario.getEmpresa().getIdEmpresa());

        for (Venta venta : ventas) {

            if (venta.getEmpresa() != null) {
                venta.getEmpresa().getNombre();
            }

            if (venta.getUsuario() != null) {
                venta.getUsuario().getNombre();
            }

            if (venta.getCliente() != null) {
                venta.getCliente().getUsuario().getNombre();
            }
        }

        return ventas;
    }

    @Transactional(readOnly = true)
    public List<Cliente> obtenerClientesDisponibles(String username) {

        Usuario usuario = sesionService.obtenerUsuarioComercial(username);

        boolean superAdmin = sesionService.esSuperAdmin(usuario);

        List<Cliente> clientes = superAdmin
                ? clienteRepository.findAll()
                : clienteRepository.findByUsuario_Empresa_IdEmpresa(
                        usuario.getEmpresa().getIdEmpresa());

        return clientes.stream()
                .filter(c -> c.getUsuario().isActivo())
                .filter(c -> c.getUsuario().getEmpresa() != null)
                .filter(c -> c.getUsuario().getEmpresa().isActivo())
                .sorted(Comparator.comparing(
                        c -> c.getUsuario().getNombre()
                        + " " + c.getUsuario().getApellidos(),
                        String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    @Transactional
    public void registrarVenta(Venta datos, List<DetalleVenta> detalles, String username) {
        Usuario usuario = sesionService.obtenerUsuarioComercial(username);
        Integer idEmpresa = sesionService.esSuperAdmin(usuario) ? datos.getId_empresa()
                : usuario.getEmpresa().getIdEmpresa();
        if (idEmpresa == null || !empresaRepository.existsByIdEmpresaAndActivoTrue(idEmpresa)) {
            throw new IllegalArgumentException("Seleccione una empresa activa");
        }
        if (datos.getId_cliente() != null) {
            Cliente cliente = clienteRepository.findById(datos.getId_cliente())
                    .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));
            if (!cliente.getUsuario().isActivo() || cliente.getUsuario().getEmpresa() == null
                    || !idEmpresa.equals(cliente.getUsuario().getEmpresa().getIdEmpresa())) {
                throw new IllegalArgumentException("El cliente no pertenece a su gimnasio");
            }
        }
        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalArgumentException("Agregue al menos un producto a la venta");
        }

        Map<Integer, Integer> cantidades = new TreeMap<>();
        for (DetalleVenta detalle : detalles) {
            if (detalle.getId_producto() == null || detalle.getCantidad() == null
                    || detalle.getCantidad() <= 0) {
                throw new IllegalArgumentException("Cantidad no válida");
            }
            cantidades.merge(detalle.getId_producto(), detalle.getCantidad(), Math::addExact);
        }

        Venta venta = new Venta();
        venta.setId_empresa(idEmpresa);
        venta.setId_usuario(usuario.getIdUsuario());
        venta.setId_cliente(datos.getId_cliente());
        venta.setFecha(LocalDateTime.now());
        venta.setTotal(BigDecimal.ZERO);
        ventaRepository.save(venta);

        BigDecimal total = BigDecimal.ZERO;
        for (var item : cantidades.entrySet()) {
            Producto producto = productoRepository.findParaActualizar(item.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
            if (!idEmpresa.equals(producto.getIdEmpresa()) || !Boolean.TRUE.equals(producto.getActivo())) {
                throw new IllegalArgumentException("Producto no disponible para este gimnasio");
            }
            int cantidad = item.getValue();
            if (producto.getExistencias() < cantidad) {
                throw new IllegalArgumentException("Stock insuficiente para el producto: " + producto.getNombre());
            }
            DetalleVenta detalle = new DetalleVenta();
            detalle.setId_venta(venta.getId_venta());
            detalle.setId_producto(item.getKey());
            detalle.setCantidad(cantidad);
            detalle.setPrecio_unitario(producto.getPrecio());
            detalle.setSubtotal(producto.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
            total = total.add(detalle.getSubtotal());
            if (total.compareTo(new BigDecimal("99999999.99")) > 0) {
                throw new IllegalArgumentException("El total supera el monto permitido");
            }
            detalleVentaRepository.save(detalle);
            producto.setExistencias(producto.getExistencias() - cantidad);
        }
        venta.setTotal(total);
    }
}
