package com.gymsystem.gymsystem.service;


import com.gymsystem.gymsystem.domain.Membresia;
import com.gymsystem.gymsystem.domain.Notificacion;
import com.gymsystem.gymsystem.domain.Usuario;
import com.gymsystem.gymsystem.repository.MembresiaRepository;
import com.gymsystem.gymsystem.repository.NotificacionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final MembresiaRepository membresiaRepository;
    private final PagoService pagoService;
    private final SesionService sesionService;

    @Transactional
    public List<Notificacion> consultarNotificaciones(String username) {
        Usuario usuario = sesionService.obtenerUsuario(username, "CLIENTE");
        LocalDate hoy = LocalDate.now();
        for (Membresia m : membresiaRepository.findByCliente_Usuario_Empresa_IdEmpresaOrderByFechaInicioDesc(
                usuario.getEmpresa().getIdEmpresa())) {
            if (!usuario.getIdUsuario().equals(m.getCliente().getUsuario().getIdUsuario())
                    || m.getFechaFin().isBefore(hoy) || Membresia.VENCIDA.equals(m.getEstado())) {
                continue;
            }
            BigDecimal pagado = pagoService.getTotalPagado(m.getIdMembresia());
            if (pagado.compareTo(m.getPrecio()) < 0) {
                crearNotificacion(usuario.getIdUsuario(), "PAGO_PENDIENTE",
                        "Posee un saldo pendiente, ya pagó: " + pagado.toPlainString()
                        + " de: " + m.getPrecio().toPlainString());
            }
            long dias = ChronoUnit.DAYS.between(hoy, m.getFechaFin());
            if (dias >= 0 && dias <= 3) {
                crearNotificacion(usuario.getIdUsuario(), "PROXIMO_VENCIMIENTO",
                        "Su membresía vence el: " + m.getFechaFin());
            }
        }
        return notificacionRepository.findByIdUsuarioOrderByFechaDesc(usuario.getIdUsuario());
    }

    private void crearNotificacion(Integer idUsuario, String tipo, String mensaje) {
        if (notificacionRepository.existsByIdUsuarioAndTipoAndMensajeAndFechaGreaterThanEqual(
                idUsuario, tipo, mensaje, LocalDate.now().atStartOfDay())) {
            return;
        }
        Notificacion n = new Notificacion();
        n.setIdUsuario(idUsuario);
        n.setTipo(tipo);
        n.setMensaje(mensaje);
        n.setFecha(LocalDateTime.now());
        n.setLeida(false);
        notificacionRepository.save(n);
    }
}
