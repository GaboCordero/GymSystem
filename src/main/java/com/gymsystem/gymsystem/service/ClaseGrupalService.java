package com.gymsystem.gymsystem.service;

import com.gymsystem.gymsystem.domain.ClaseGrupal;
import com.gymsystem.gymsystem.domain.Notificacion;
import com.gymsystem.gymsystem.domain.ReservaClase;
import com.gymsystem.gymsystem.domain.Usuario;
import com.gymsystem.gymsystem.repository.ClaseGrupalRepository;
import com.gymsystem.gymsystem.repository.NotificacionRepository;
import com.gymsystem.gymsystem.repository.ReservaClaseRepository;
import com.gymsystem.gymsystem.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClaseGrupalService {

    private static final int CUPO_LIMITE = 200;

    private final ClaseGrupalRepository claseGrupalRepository;
    private final ReservaClaseRepository reservaClaseRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacionRepository notificacionRepository;
    private final SesionService sesionService;

    // HU-09: gestión de clases por el administrador

    @Transactional(readOnly = true)
    public List<ClaseGrupal> getClases(String usernameActual) {
        Usuario administrador = sesionService.obtenerUsuario(usernameActual, "ADMIN");
        return claseGrupalRepository.findByEmpresa_IdEmpresaOrderByFechaHoraInicioDesc(
                administrador.getEmpresa().getIdEmpresa());
    }

    @Transactional(readOnly = true)
    public ClaseGrupal getClase(Integer idClase, String usernameActual) {

        Usuario administrador = sesionService.obtenerUsuario(usernameActual, "ADMIN");

        ClaseGrupal clase = claseGrupalRepository.findById(idClase).orElse(null);

        if (clase == null || !sesionService.mismaEmpresa(
                administrador, clase.getEmpresa().getIdEmpresa())) {
            return null;
        }

        return clase;
    }

    @Transactional(readOnly = true)
    public List<Usuario> getEntrenadoresActivos(String usernameActual) {

        Usuario administrador = sesionService.obtenerUsuario(usernameActual, "ADMIN");

        return usuarioRepository.findByEmpresa_IdEmpresa(
                administrador.getEmpresa().getIdEmpresa())
                .stream()
                .filter(this::esEntrenadorActivo)
                .sorted(Comparator.comparing(Usuario::getNombre)
                        .thenComparing(Usuario::getApellidos))
                .toList();
    }

    // Cantidad de reservas activas por clase del gimnasio del usuario en sesión
    @Transactional(readOnly = true)
    public Map<Integer, Long> getOcupacion(String usernameActual, String rol) {

        Usuario usuario = sesionService.obtenerUsuario(usernameActual, rol);

        Map<Integer, Long> ocupacion = new HashMap<>();

        for (Object[] fila : reservaClaseRepository.contarActivasPorClase(
                usuario.getEmpresa().getIdEmpresa())) {
            ocupacion.put((Integer) fila[0], (Long) fila[1]);
        }

        return ocupacion;
    }

    // READ_COMMITTED: después de obtener el bloqueo, los conteos leen los datos ya confirmados
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ClaseGrupal guardar(ClaseGrupal datos, Integer idEntrenador,
            String usernameActual) {

        Usuario administrador = sesionService.obtenerUsuario(usernameActual, "ADMIN");

        validarDatos(datos);

        Usuario entrenador = validarEntrenador(idEntrenador, administrador);

        LocalDateTime ahora = LocalDateTime.now();
        ClaseGrupal clase;

        if (datos.getIdClase() == null) {

            if (!datos.getFechaHoraInicio().isAfter(ahora)) {
                throw new IllegalArgumentException(
                        "La fecha de inicio debe ser posterior a la fecha actual");
            }

            clase = new ClaseGrupal();
            clase.setEmpresa(administrador.getEmpresa());
            clase.setActiva(true);

        } else {

            clase = claseGrupalRepository.findParaActualizar(datos.getIdClase())
                    .orElseThrow(() -> new IllegalArgumentException("Clase no encontrada"));

            if (!sesionService.mismaEmpresa(administrador, clase.getEmpresa().getIdEmpresa())) {
                throw new IllegalArgumentException("La clase no pertenece a su gimnasio");
            }

            if (clase.getFechaHoraFin().isBefore(ahora)) {
                throw new IllegalArgumentException("No se puede modificar una clase finalizada");
            }

            if (!datos.getFechaHoraInicio().equals(clase.getFechaHoraInicio())
                    && !datos.getFechaHoraInicio().isAfter(ahora)) {
                throw new IllegalArgumentException(
                        "La fecha de inicio debe ser posterior a la fecha actual");
            }

            long reservasActivas = reservaClaseRepository.countByClase_IdClaseAndEstado(
                    clase.getIdClase(), ReservaClase.ACTIVA);

            if (reservasActivas > 0 && (!datos.getFechaHoraInicio().equals(clase.getFechaHoraInicio())
                    || !datos.getFechaHoraFin().equals(clase.getFechaHoraFin()))) {
                throw new IllegalArgumentException("No se puede cambiar el horario de una clase con reservas activas");
            }
            if (datos.getCupoMaximo() < reservasActivas) {
                throw new IllegalArgumentException(
                        "El cupo no puede ser menor que las reservas activas de la clase");
            }
        }

        if (clase.isActiva() && claseGrupalRepository.contarTraslapesEntrenador(
                entrenador.getIdUsuario(), idOrCero(clase.getIdClase()),
                datos.getFechaHoraInicio(), datos.getFechaHoraFin()) > 0) {
            throw new IllegalArgumentException("El entrenador ya tiene otra clase en ese horario");
        }

        clase.setEntrenador(entrenador);
        clase.setNombre(datos.getNombre().trim());
        clase.setDescripcion(datos.getDescripcion() == null || datos.getDescripcion().isBlank()
                ? null : datos.getDescripcion().trim());
        clase.setFechaHoraInicio(datos.getFechaHoraInicio());
        clase.setFechaHoraFin(datos.getFechaHoraFin());
        clase.setCupoMaximo(datos.getCupoMaximo());

        return claseGrupalRepository.save(clase);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void cambiarEstado(Integer idClase, String usernameActual) {

        Usuario administrador = sesionService.obtenerUsuario(usernameActual, "ADMIN");

        ClaseGrupal clase = claseGrupalRepository.findParaActualizar(idClase)
                .orElseThrow(() -> new IllegalArgumentException("Clase no encontrada"));

        if (!sesionService.mismaEmpresa(administrador, clase.getEmpresa().getIdEmpresa())) {
            throw new IllegalArgumentException("La clase no pertenece a su gimnasio");
        }

        LocalDateTime ahora = LocalDateTime.now();

        if (clase.isActiva()) {

            // Se conservan las reservas; se avisa a los clientes de una clase futura
            if (clase.getFechaHoraInicio().isAfter(ahora)) {
                for (ReservaClase reserva : reservaClaseRepository.findByClase_IdClaseAndEstado(
                        idClase, ReservaClase.ACTIVA)) {
                    notificar(reserva.getCliente().getUsuario().getIdUsuario());
                }
            }

            clase.setActiva(false);

        } else {

            if (!clase.getFechaHoraInicio().isAfter(ahora)) {
                throw new IllegalArgumentException(
                        "No se puede activar una clase cuyo horario ya pasó");
            }

            if (!esEntrenadorActivo(clase.getEntrenador())) {
                throw new IllegalArgumentException(
                        "El entrenador de la clase no está activo; edite la clase y seleccione otro");
            }

            if (claseGrupalRepository.contarTraslapesEntrenador(
                    clase.getEntrenador().getIdUsuario(), clase.getIdClase(),
                    clase.getFechaHoraInicio(), clase.getFechaHoraFin()) > 0) {
                throw new IllegalArgumentException("El entrenador ya tiene otra clase en ese horario");
            }

            for (ReservaClase reserva : reservaClaseRepository.findByClase_IdClaseAndEstado(
                    idClase, ReservaClase.ACTIVA)) {
                if (reservaClaseRepository.contarTraslapesCliente(reserva.getCliente().getIdCliente(),
                        idClase, clase.getFechaHoraInicio(), clase.getFechaHoraFin()) > 0) {
                    throw new IllegalArgumentException("Una reserva activa se traslapa con otra clase del cliente");
                }
            }
            clase.setActiva(true);
        }

        claseGrupalRepository.save(clase);
    }

    // HU-10: clases y participantes del entrenador en sesión

    @Transactional(readOnly = true)
    public List<ClaseGrupal> getMisClases(String usernameActual) {
        Usuario entrenador = sesionService.obtenerUsuario(usernameActual, "ENTRENADOR");
        return claseGrupalRepository
                .findByEntrenador_IdUsuarioAndEmpresa_IdEmpresaOrderByFechaHoraInicioAsc(
                        entrenador.getIdUsuario(), entrenador.getEmpresa().getIdEmpresa());
    }

    @Transactional(readOnly = true)
    public ClaseGrupal getClaseDelEntrenador(Integer idClase, String usernameActual) {

        Usuario entrenador = sesionService.obtenerUsuario(usernameActual, "ENTRENADOR");

        ClaseGrupal clase = claseGrupalRepository.findById(idClase).orElse(null);

        if (clase == null
                || !sesionService.mismaEmpresa(entrenador, clase.getEmpresa().getIdEmpresa())
                || !clase.getEntrenador().getIdUsuario().equals(entrenador.getIdUsuario())) {
            return null;
        }

        return clase;
    }

    @Transactional(readOnly = true)
    public List<ReservaClase> getParticipantes(Integer idClase, String usernameActual) {

        // Solo el entrenador responsable puede ver los participantes
        if (getClaseDelEntrenador(idClase, usernameActual) == null) {
            throw new IllegalArgumentException("Clase no encontrada");
        }

        return reservaClaseRepository.findParticipantes(idClase);
    }

    private void validarDatos(ClaseGrupal datos) {

        if (datos.getNombre() == null || datos.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre de la clase es obligatorio");
        }

        if (datos.getNombre().trim().length() > 100) {
            throw new IllegalArgumentException("El nombre supera la longitud permitida");
        }

        if (datos.getDescripcion() != null && datos.getDescripcion().length() > 255) {
            throw new IllegalArgumentException("La descripción supera la longitud permitida");
        }

        if (datos.getFechaHoraInicio() == null || datos.getFechaHoraFin() == null) {
            throw new IllegalArgumentException("Indique la fecha y hora de inicio y de fin");
        }

        if (!datos.getFechaHoraFin().isAfter(datos.getFechaHoraInicio())) {
            throw new IllegalArgumentException(
                    "La hora de fin debe ser posterior a la hora de inicio");
        }

        if (datos.getCupoMaximo() == null || datos.getCupoMaximo() < 1
                || datos.getCupoMaximo() > CUPO_LIMITE) {
            throw new IllegalArgumentException("El cupo máximo debe estar entre 1 y 200");
        }
    }

    private Usuario validarEntrenador(Integer idEntrenador, Usuario administrador) {

        if (idEntrenador == null) {
            throw new IllegalArgumentException("Seleccione el entrenador responsable");
        }

        Usuario entrenador = usuarioRepository.findById(idEntrenador)
                .orElseThrow(() -> new IllegalArgumentException("Entrenador no encontrado"));

        if (entrenador.getEmpresa() == null || !sesionService.mismaEmpresa(
                administrador, entrenador.getEmpresa().getIdEmpresa())) {
            throw new IllegalArgumentException("El entrenador no pertenece a su gimnasio");
        }

        if (!esEntrenadorActivo(entrenador)) {
            throw new IllegalArgumentException("El usuario seleccionado no es un entrenador activo");
        }

        return entrenador;
    }

    private boolean esEntrenadorActivo(Usuario usuario) {
        return usuario.isActivo() && usuario.getRoles().stream()
                .anyMatch(r -> r.getRol().equals("ENTRENADOR"));
    }

    private Integer idOrCero(Integer id) {
        return id == null ? 0 : id;
    }

    private void notificar(Integer idUsuario) {
        Notificacion notificacion = new Notificacion();
        notificacion.setIdUsuario(idUsuario);
        notificacion.setTipo("CLASE_SUSPENDIDA");
        notificacion.setMensaje("Una de sus clases reservadas fue suspendida por el gimnasio.");
        notificacion.setFecha(LocalDateTime.now());
        notificacion.setLeida(false);
        notificacionRepository.save(notificacion);
    }
}