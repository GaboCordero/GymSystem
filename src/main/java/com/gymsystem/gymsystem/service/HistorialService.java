package com.gymsystem.gymsystem.service;

import com.gymsystem.gymsystem.domain.Asistencia;
import com.gymsystem.gymsystem.domain.Pago;
import com.gymsystem.gymsystem.domain.Usuario;
import com.gymsystem.gymsystem.repository.AsistenciaRepository;
import com.gymsystem.gymsystem.repository.PagoRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class HistorialService {

    private final PagoRepository pagoRepository;
    private final AsistenciaRepository asistenciaRepository;
    private final SesionService sesionService;

    @Transactional(readOnly = true)
    public List<Pago> getPagos(String usernameActual) {

        Usuario usuario = sesionService.obtenerUsuario(
                usernameActual, "CLIENTE");

        return pagoRepository
                .findByMembresia_Cliente_Usuario_IdUsuarioAndMembresia_Plan_Empresa_IdEmpresaOrderByFechaPagoDesc(
                        usuario.getIdUsuario(),
                        usuario.getEmpresa().getIdEmpresa());
    }

    @Transactional(readOnly = true)
    public List<Asistencia> getAsistencias(String usernameActual) {

        Usuario usuario = sesionService.obtenerUsuario(
                usernameActual, "CLIENTE");

        return asistenciaRepository
                .findByCliente_Usuario_IdUsuarioAndCliente_Usuario_Empresa_IdEmpresaOrderByFechaAsistenciaDesc(
                        usuario.getIdUsuario(),
                        usuario.getEmpresa().getIdEmpresa());
    }

    public BigDecimal getTotalPagado(List<Pago> pagos) {

        return pagos.stream()
                .map(Pago::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}