package com.gymsystem.gymsystem.service;

import com.gymsystem.gymsystem.domain.ContratacionNutricional;
import com.gymsystem.gymsystem.domain.PagoNutricional;
import com.gymsystem.gymsystem.domain.Usuario;
import com.gymsystem.gymsystem.repository.ContratacionNutricionalRepository;
import com.gymsystem.gymsystem.repository.PagoNutricionalRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PagoNutricionalService {

    private final PagoNutricionalRepository pagoNutricionalRepository;
    private final ContratacionNutricionalRepository contratacionNutricionalRepository;
    private final SesionService sesionService;

    public static final List<String> METODOS_PAGO = List.of(
            "EFECTIVO", "TARJETA", "SINPE", "TRANSFERENCIA"
    );

    @Transactional(readOnly = true)
    public List<PagoNutricional> getPagos(String usernameActual) {
        Usuario admin = sesionService.obtenerUsuario(usernameActual, "ADMIN");
        return pagoNutricionalRepository
                .findByContratacionNutricional_Cliente_Usuario_Empresa_IdEmpresaOrderByFechaPagoDesc(
                        admin.getEmpresa().getIdEmpresa());
    }

    @Transactional(readOnly = true)
    public List<PagoNutricional> getPagosPorContratacion(Integer idContratacion, String usernameActual) {
        Usuario admin = sesionService.obtenerUsuario(usernameActual, "ADMIN");
        ContratacionNutricional contratacion =
                contratacionNutricionalRepository.findById(idContratacion).orElse(null);

        if (contratacion == null || contratacion.getCliente().getUsuario().getEmpresa() == null
                || !sesionService.mismaEmpresa(
                        admin, contratacion.getCliente().getUsuario().getEmpresa().getIdEmpresa())) {
            return List.of();
        }

        return pagoNutricionalRepository
                .findByContratacionNutricional_IdContratacionNutricionalOrderByFechaPagoDesc(
                        idContratacion);
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalPagado(Integer idContratacion) {
        return pagoNutricionalRepository
                .findByContratacionNutricional_IdContratacionNutricionalOrderByFechaPagoDesc(
                        idContratacion)
                .stream()
                .map(PagoNutricional::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional(readOnly = true)
    public BigDecimal getSaldoPendiente(ContratacionNutricional contratacion) {
        BigDecimal pagado = getTotalPagado(contratacion.getIdContratacionNutricional());
        BigDecimal saldo = contratacion.getPrecio().subtract(pagado);
        return saldo.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : saldo;
    }

    @Transactional(isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public PagoNutricional registrarPago(Integer idContratacion, BigDecimal monto,
            String metodoPago, String referencia, String usernameActual) {

        Usuario admin = sesionService.obtenerUsuario(usernameActual, "ADMIN");

        if (idContratacion == null || monto == null || metodoPago == null || metodoPago.isBlank()) {
            throw new IllegalArgumentException("Complete los campos obligatorios del pago");
        }

        ContratacionNutricional contratacion = contratacionNutricionalRepository
                .findParaActualizar(idContratacion)
                .orElseThrow(() -> new IllegalArgumentException("Contratación nutricional no encontrada"));

        if (contratacion.getCliente().getUsuario().getEmpresa() == null
                || !sesionService.mismaEmpresa(
                        admin, contratacion.getCliente().getUsuario().getEmpresa().getIdEmpresa())) {
            throw new IllegalArgumentException("La contratación no pertenece a su gimnasio");
        }

        if ("VENCIDA".equals(contratacion.getEstado()) || contratacion.getFechaFin().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La contratación está vencida; no admite pagos");
        }

        if (monto.compareTo(BigDecimal.ZERO) <= 0 || monto.scale() > 2) {
            throw new IllegalArgumentException("El monto no es válido");
        }

        BigDecimal saldoActual = getSaldoPendiente(contratacion);
        if (saldoActual.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La contratación ya está pagada por completo");
        }

        if (monto.compareTo(saldoActual) > 0) {
            throw new IllegalArgumentException("El monto supera el saldo pendiente");
        }

        if (!METODOS_PAGO.contains(metodoPago.trim().toUpperCase())) {
            throw new IllegalArgumentException("Método de pago no válido");
        }

        if (referencia != null && referencia.trim().length() > 50) {
            throw new IllegalArgumentException("La referencia supera la longitud permitida");
        }

        PagoNutricional pago = new PagoNutricional();
        pago.setContratacionNutricional(contratacion);
        pago.setMonto(monto);
        pago.setFechaPago(LocalDateTime.now());
        pago.setMetodoPago(metodoPago.trim().toUpperCase());
        pago.setReferencia(referencia != null && !referencia.isBlank() ? referencia.trim() : null);
        pago.setUsuarioRegistro(admin);

        PagoNutricional guardado = pagoNutricionalRepository.save(pago);

        BigDecimal nuevoSaldo = getSaldoPendiente(contratacion);
        if (nuevoSaldo.compareTo(BigDecimal.ZERO) <= 0
                && !contratacion.getFechaFin().isBefore(LocalDate.now())) {
            contratacion.setEstado("ACTIVA");
            contratacionNutricionalRepository.save(contratacion);
        }

        return guardado;
    }
}