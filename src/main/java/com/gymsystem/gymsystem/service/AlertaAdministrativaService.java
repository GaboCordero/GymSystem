package com.gymsystem.gymsystem.service;

import com.gymsystem.gymsystem.domain.ContratacionNutricional;
import com.gymsystem.gymsystem.domain.Membresia;
import com.gymsystem.gymsystem.domain.Notificacion;
import com.gymsystem.gymsystem.domain.PagoNutricional;
import com.gymsystem.gymsystem.domain.Usuario;
import com.gymsystem.gymsystem.repository.ContratacionNutricionalRepository;
import com.gymsystem.gymsystem.repository.MembresiaRepository;
import com.gymsystem.gymsystem.repository.NotificacionRepository;
import com.gymsystem.gymsystem.repository.PagoNutricionalRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AlertaAdministrativaService {

    private final NotificacionRepository notificacionRepository;
    private final MembresiaRepository membresiaRepository;
    private final ContratacionNutricionalRepository contratacionNutricionalRepository;
    private final PagoNutricionalRepository pagoNutricionalRepository;
    private final SesionService sesionService;
    private final PagoService pagoService;

    public record AlertaItem(
            String categoria,
            String nivel,
            String clienteNombre,
            String detalle,
            String fechaReferencia,
            String estado
    ) {}

    @Transactional
    public List<AlertaItem> generarYConsultarAlertas(String usernameActual) {
        Usuario admin = sesionService.obtenerUsuario(usernameActual, "ADMIN");
        Integer idEmpresa = admin.getEmpresa().getIdEmpresa();
        LocalDate hoy = LocalDate.now();
        List<AlertaItem> alertas = new ArrayList<>();

        List<Membresia> membresias = membresiaRepository.findByCliente_Usuario_Empresa_IdEmpresaOrderByFechaInicioDesc(idEmpresa).stream()
                .filter(m -> m.getCliente() != null
                && m.getCliente().getUsuario() != null
                && m.getCliente().getUsuario().getEmpresa() != null
                && idEmpresa.equals(m.getCliente().getUsuario().getEmpresa().getIdEmpresa()))
                .toList();

        for (Membresia m : membresias) {
            if (m.getFechaFin() == null) {
                continue;
            }
            String clienteNombre = m.getCliente().getUsuario().getNombre() + " "
                    + m.getCliente().getUsuario().getApellidos();
            long diasRestantes = ChronoUnit.DAYS.between(hoy, m.getFechaFin());

            if (diasRestantes < 0) {
                String mensaje = "Membresía vencida de " + clienteNombre
                        + " (" + m.getPlan().getNombre() + ")";
                registrarSiNoExisteHoy(admin.getIdUsuario(), "ALERTA_MEMBRESIA_VENCIDA", mensaje);
                alertas.add(new AlertaItem(
                        "MEMBRESIA",
                        "danger",
                        clienteNombre,
                        m.getPlan().getNombre(),
                        m.getFechaFin().toString(),
                        "VENCIDA"
                ));
            } else if (diasRestantes <= 7) {
                String mensaje = "Membresía por vencer (" + diasRestantes + " días) de "
                        + clienteNombre + " (" + m.getPlan().getNombre() + ")";
                registrarSiNoExisteHoy(admin.getIdUsuario(), "ALERTA_MEMBRESIA_POR_VENCER", mensaje);
                alertas.add(new AlertaItem(
                        "MEMBRESIA",
                        "warning",
                        clienteNombre,
                        m.getPlan().getNombre() + " (" + diasRestantes + " d)",
                        m.getFechaFin().toString(),
                        "POR_VENCER"
                ));
            }
            BigDecimal saldoMembresia = m.getPrecio().subtract(pagoService.getTotalPagado(m.getIdMembresia()));
            if (saldoMembresia.signum() > 0 && diasRestantes >= 0) {
                String detalle = m.getPlan().getNombre() + " - Saldo: ₡" + saldoMembresia;
                registrarSiNoExisteHoy(admin.getIdUsuario(), "ALERTA_PAGO_MEMBRESIA",
                        "Saldo pendiente de ₡" + saldoMembresia + " en membresía de "
                        + clienteNombre + " (" + m.getPlan().getNombre() + ")");
                alertas.add(new AlertaItem("PAGO_PENDIENTE", "info", clienteNombre,
                        detalle, m.getFechaFin().toString(), "PENDIENTE"));
            }
        }

        contratacionNutricionalRepository.marcarVencidas(hoy, idEmpresa);
        List<ContratacionNutricional> contrataciones = contratacionNutricionalRepository
                .findByCliente_Usuario_Empresa_IdEmpresaOrderByIdContratacionNutricionalDesc(idEmpresa);

        for (ContratacionNutricional c : contrataciones) {
            if (c.getFechaFin() == null) {
                continue;
            }
            String clienteNombre = c.getCliente().getUsuario().getNombre() + " "
                    + c.getCliente().getUsuario().getApellidos();
            long diasRestantes = ChronoUnit.DAYS.between(hoy, c.getFechaFin());

            BigDecimal pagado = pagoNutricionalRepository
                    .findByContratacionNutricional_IdContratacionNutricionalOrderByFechaPagoDesc(
                            c.getIdContratacionNutricional())
                    .stream()
                    .map(PagoNutricional::getMonto)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal saldo = c.getPrecio().subtract(pagado);
            if (saldo.compareTo(BigDecimal.ZERO) < 0) {
                saldo = BigDecimal.ZERO;
            }

            if (diasRestantes < 0) {
                String mensaje = "Plan nutricional vencido de " + clienteNombre
                        + " (" + c.getPlanNutricional().getNombre() + ")";
                registrarSiNoExisteHoy(admin.getIdUsuario(), "ALERTA_NUTRICION_VENCIDA", mensaje);
                alertas.add(new AlertaItem(
                        "NUTRICION_VENCIMIENTO",
                        "danger",
                        clienteNombre,
                        c.getPlanNutricional().getNombre(),
                        c.getFechaFin().toString(),
                        "VENCIDA"
                ));
            } else if (diasRestantes <= 7) {
                String mensaje = "Plan nutricional por vencer (" + diasRestantes + " días) de "
                        + clienteNombre + " (" + c.getPlanNutricional().getNombre() + ")";
                registrarSiNoExisteHoy(admin.getIdUsuario(), "ALERTA_NUTRICION_POR_VENCER", mensaje);
                alertas.add(new AlertaItem(
                        "NUTRICION_VENCIMIENTO",
                        "warning",
                        clienteNombre,
                        c.getPlanNutricional().getNombre() + " (" + diasRestantes + " d)",
                        c.getFechaFin().toString(),
                        "POR_VENCER"
                ));
            }

            if (saldo.compareTo(BigDecimal.ZERO) > 0 && diasRestantes >= 0 && !"VENCIDA".equals(c.getEstado())) {
                String mensaje = "Saldo pendiente de ₡" + saldo + " en plan nutricional de "
                        + clienteNombre + " (" + c.getPlanNutricional().getNombre() + ")";
                registrarSiNoExisteHoy(admin.getIdUsuario(), "ALERTA_PAGO_PENDIENTE", mensaje);
                alertas.add(new AlertaItem(
                        "PAGO_PENDIENTE",
                        "info",
                        clienteNombre,
                        c.getPlanNutricional().getNombre() + " - Saldo: ₡" + saldo,
                        c.getFechaInicio().toString(),
                        "PENDIENTE"
                ));
            }
        }

        return alertas;
    }

    @Transactional(readOnly = true)
    public List<Notificacion> getNotificacionesAdmin(String usernameActual) {
        Usuario admin = sesionService.obtenerUsuario(usernameActual, "ADMIN");
        return notificacionRepository.findAll().stream()
                .filter(n -> admin.getIdUsuario().equals(n.getIdUsuario()))
                .sorted((a, b) -> {
                    if (a.getFecha() == null && b.getFecha() == null) return 0;
                    if (a.getFecha() == null) return 1;
                    if (b.getFecha() == null) return -1;
                    return b.getFecha().compareTo(a.getFecha());
                })
                .toList();
    }

    @Transactional
    public void marcarLeida(Integer idNotificacion, String usernameActual) {
        Usuario admin = sesionService.obtenerUsuario(usernameActual, "ADMIN");
        Notificacion notificacion = notificacionRepository.findById(idNotificacion).orElse(null);
        if (notificacion != null && admin.getIdUsuario().equals(notificacion.getIdUsuario())) {
            notificacion.setLeida(true);
            notificacionRepository.save(notificacion);
        }
    }

    private void registrarSiNoExisteHoy(Integer idUsuario, String tipo, String mensaje) {
        LocalDateTime inicioDia = LocalDate.now().atStartOfDay();
        boolean yaExiste = notificacionRepository.findAll().stream()
                .filter(n -> idUsuario.equals(n.getIdUsuario()))
                .anyMatch(n -> tipo.equals(n.getTipo())
                        && mensaje.equals(n.getMensaje())
                        && n.getFecha() != null
                        && !n.getFecha().isBefore(inicioDia));

        if (!yaExiste) {
            Notificacion n = new Notificacion();
            n.setIdUsuario(idUsuario);
            n.setTipo(tipo);
            n.setMensaje(mensaje);
            n.setFecha(LocalDateTime.now());
            n.setLeida(false);
            notificacionRepository.save(n);
        }
    }
}