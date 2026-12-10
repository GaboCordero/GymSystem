package com.gymsystem.gymsystem.service;

import com.gymsystem.gymsystem.domain.Cliente;
import com.gymsystem.gymsystem.domain.Notificacion;
import com.gymsystem.gymsystem.domain.PlanNutricional;
import com.gymsystem.gymsystem.domain.PlanNutricionalCliente;
import com.gymsystem.gymsystem.domain.Usuario;
import com.gymsystem.gymsystem.repository.ClienteRepository;
import com.gymsystem.gymsystem.repository.NotificacionRepository;
import com.gymsystem.gymsystem.repository.PlanNutricionalClienteRepository;
import com.gymsystem.gymsystem.repository.PlanNutricionalRepository;
import com.gymsystem.gymsystem.repository.UsuarioRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PlanNutricionalClienteService {

    private final PlanNutricionalClienteRepository planNutricionalClienteRepository;
    private final PlanNutricionalRepository planNutricionalRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final SesionService sesionService;
    private final NotificacionRepository notificacionRepository;

    @Transactional(readOnly = true)
    public List<PlanNutricionalCliente> getAsignaciones(String usernameActual) {
        Usuario entrenador = sesionService.obtenerUsuario(usernameActual, "ENTRENADOR");
        return planNutricionalClienteRepository
                .findByPlanNutricional_Empresa_IdEmpresaOrderByIdPlanNutricionalClienteDesc(
                        entrenador.getEmpresa().getIdEmpresa());
    }

    @Transactional(readOnly = true)
    public List<Cliente> getClientesDisponibles(String usernameActual) {
        Usuario entrenador = sesionService.obtenerUsuario(usernameActual, "ENTRENADOR");
        return clienteRepository.findByUsuario_Empresa_IdEmpresa(
                entrenador.getEmpresa().getIdEmpresa())
                .stream()
                .filter(c -> c.getUsuario().isActivo())
                .toList();
    }

    @Transactional
    public void asignarPlanNutricional(Integer idCliente, Integer idPlanNutricional,
            String observaciones, String usernameActual) {

        Usuario entrenador = sesionService.obtenerUsuario(usernameActual, "ENTRENADOR");

        if (idCliente == null || idPlanNutricional == null) {
            throw new IllegalArgumentException("Seleccione el cliente y el plan nutricional");
        }

        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));

        if (cliente.getUsuario().getEmpresa() == null || !sesionService.mismaEmpresa(
                entrenador, cliente.getUsuario().getEmpresa().getIdEmpresa())) {
            throw new IllegalArgumentException("El cliente no pertenece a su gimnasio");
        }

        if (!cliente.getUsuario().isActivo()) {
            throw new IllegalArgumentException("La cuenta del cliente está inactiva");
        }

        PlanNutricional plan = planNutricionalRepository.findById(idPlanNutricional)
                .orElseThrow(() -> new IllegalArgumentException("Plan nutricional no encontrado"));

        if (!sesionService.mismaEmpresa(entrenador, plan.getEmpresa().getIdEmpresa())) {
            throw new IllegalArgumentException("El plan nutricional no pertenece a su gimnasio");
        }

        if (!plan.isActivo()) {
            throw new IllegalArgumentException("El plan nutricional seleccionado está inactivo");
        }

        if (observaciones != null && observaciones.length() > 255) {
            throw new IllegalArgumentException("Las observaciones superan la longitud permitida");
        }

        List<PlanNutricionalCliente> anteriores = planNutricionalClienteRepository
                .findByCliente_IdClienteAndActivaTrue(idCliente);

        for (PlanNutricionalCliente anterior : anteriores) {
            anterior.setActiva(false);
        }

        planNutricionalClienteRepository.saveAll(anteriores);

        PlanNutricionalCliente asignacion = new PlanNutricionalCliente();
        asignacion.setPlanNutricional(plan);
        asignacion.setCliente(cliente);
        asignacion.setEntrenador(entrenador);
        asignacion.setFechaAsignacion(LocalDate.now());
        asignacion.setObservaciones(observaciones);
        asignacion.setActiva(true);

        planNutricionalClienteRepository.save(asignacion);

        Notificacion notificacion = new Notificacion();
        notificacion.setIdUsuario(cliente.getUsuario().getIdUsuario());
        notificacion.setTipo("NUEVO_PLAN_NUTRICIONAL");
        notificacion.setMensaje("Se te ha asignado un nuevo plan nutricional.");
        notificacion.setFecha(LocalDateTime.now());
        notificacion.setLeida(false);

        notificacionRepository.save(notificacion);
    }

    @Transactional(readOnly = true)
    public PlanNutricionalCliente getPlanActual(String usernameCliente) {

        Usuario usuario = usuarioRepository.findByUsername(usernameCliente);

        if (usuario == null) {
            return null;
        }

        return planNutricionalClienteRepository
                .findFirstByCliente_Usuario_IdUsuarioAndActivaTrueOrderByIdPlanNutricionalClienteDesc(
                        usuario.getIdUsuario());
    }
}