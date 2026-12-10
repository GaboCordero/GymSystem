package com.gymsystem.gymsystem.service;

import com.gymsystem.gymsystem.domain.ClaseGrupal;
import com.gymsystem.gymsystem.domain.Cliente;
import com.gymsystem.gymsystem.domain.ReservaClase;
import com.gymsystem.gymsystem.domain.Usuario;
import com.gymsystem.gymsystem.repository.ClaseGrupalRepository;
import com.gymsystem.gymsystem.repository.ClienteRepository;
import com.gymsystem.gymsystem.repository.ReservaClaseRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReservaClaseService {

    private final ReservaClaseRepository reservaClaseRepository;
    private final ClaseGrupalRepository claseGrupalRepository;
    private final ClienteRepository clienteRepository;
    private final SesionService sesionService;

    // HU-11: clases disponibles, reserva y cancelación por el cliente en sesión

    @Transactional(readOnly = true)
    public List<ClaseGrupal> getClasesDisponibles(String usernameActual) {
        Usuario usuario = sesionService.obtenerUsuario(usernameActual, "CLIENTE");
        return claseGrupalRepository
                .findByEmpresa_IdEmpresaAndActivaTrueAndFechaHoraInicioAfterOrderByFechaHoraInicioAsc(
                        usuario.getEmpresa().getIdEmpresa(), LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public List<ReservaClase> getMisReservas(String usernameActual) {

        Cliente cliente = buscarCliente(usernameActual);

        if (cliente == null) {
            return List.of();
        }

        return reservaClaseRepository.findReservasDelCliente(cliente.getIdCliente());
    }

    @Transactional(readOnly = true)
    public Set<Integer> getIdsClasesReservadas(String usernameActual) {
        return getMisReservas(usernameActual).stream()
                .filter(r -> ReservaClase.ACTIVA.equals(r.getEstado()))
                .map(r -> r.getClase().getIdClase())
                .collect(Collectors.toSet());
    }

    /*
     * Evita sobrecupos: se bloquea la fila de la clase (SELECT ... FOR UPDATE) y,
     * con READ_COMMITTED, el conteo posterior ve las reservas confirmadas por
     * otras transacciones que tenían el bloqueo antes.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void reservar(Integer idClase, String usernameActual) {

        Cliente cliente = obtenerCliente(usernameActual);

        if (idClase == null) {
            throw new IllegalArgumentException("Seleccione una clase");
        }

        ClaseGrupal clase = claseGrupalRepository.findParaActualizar(idClase)
                .orElseThrow(() -> new IllegalArgumentException("Clase no encontrada"));

        if (!sesionService.mismaEmpresa(cliente.getUsuario(), clase.getEmpresa().getIdEmpresa())) {
            throw new IllegalArgumentException("Clase no encontrada");
        }

        if (!clase.isActiva()) {
            throw new IllegalArgumentException("La clase no está disponible");
        }

        if (!clase.getFechaHoraInicio().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("La clase ya inició o finalizó");
        }

        ReservaClase reserva = reservaClaseRepository
                .findByClase_IdClaseAndCliente_IdCliente(idClase, cliente.getIdCliente())
                .orElse(null);

        if (reserva != null && ReservaClase.ACTIVA.equals(reserva.getEstado())) {
            throw new IllegalArgumentException("Ya tiene una reserva activa en esta clase");
        }

        if (reservaClaseRepository.contarTraslapesCliente(cliente.getIdCliente(), idClase,
                clase.getFechaHoraInicio(), clase.getFechaHoraFin()) > 0) {
            throw new IllegalArgumentException("Ya tiene otra clase reservada en ese horario");
        }

        long ocupados = reservaClaseRepository.countByClase_IdClaseAndEstado(
                idClase, ReservaClase.ACTIVA);

        if (ocupados >= clase.getCupoMaximo()) {
            throw new IllegalArgumentException("La clase no tiene cupos disponibles");
        }

        // Si existía una reserva cancelada se reactiva (una fila por cliente y clase)
        if (reserva == null) {
            reserva = new ReservaClase();
            reserva.setClase(clase);
            reserva.setCliente(cliente);
        }

        reserva.setEstado(ReservaClase.ACTIVA);
        reserva.setFechaReserva(LocalDateTime.now());
        reserva.setFechaCancelacion(null);

        reservaClaseRepository.save(reserva);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void cancelar(Integer idReserva, String usernameActual) {

        Cliente cliente = obtenerCliente(usernameActual);

        if (idReserva == null) {
            throw new IllegalArgumentException("Reserva no encontrada");
        }

        ReservaClase reserva = reservaClaseRepository.findById(idReserva)
                .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada"));

        // No se revela si la reserva existe cuando pertenece a otro cliente
        if (!reserva.getCliente().getIdCliente().equals(cliente.getIdCliente())) {
            throw new IllegalArgumentException("Reserva no encontrada");
        }

        ClaseGrupal clase = claseGrupalRepository.findParaActualizar(
                reserva.getClase().getIdClase())
                .orElseThrow(() -> new IllegalArgumentException("Clase no encontrada"));

        if (!ReservaClase.ACTIVA.equals(reserva.getEstado())) {
            throw new IllegalArgumentException("La reserva ya fue cancelada");
        }

        if (!clase.getFechaHoraInicio().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("No se puede cancelar una clase que ya inició");
        }

        reserva.setEstado(ReservaClase.CANCELADA);
        reserva.setFechaCancelacion(LocalDateTime.now());

        reservaClaseRepository.save(reserva);
    }

    private Cliente obtenerCliente(String usernameActual) {

        Cliente cliente = buscarCliente(usernameActual);

        if (cliente == null) {
            throw new IllegalArgumentException("Su usuario no está registrado como cliente");
        }

        return cliente;
    }

    private Cliente buscarCliente(String usernameActual) {
        Usuario usuario = sesionService.obtenerUsuario(usernameActual, "CLIENTE");
        return clienteRepository.findByUsuario_IdUsuario(usuario.getIdUsuario()).orElse(null);
    }
}