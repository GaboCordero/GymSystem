package com.gymsystem.gymsystem.service;

import com.gymsystem.gymsystem.domain.Asistencia;
import com.gymsystem.gymsystem.domain.Cliente;
import com.gymsystem.gymsystem.domain.Usuario;
import com.gymsystem.gymsystem.repository.AsistenciaRepository;
import com.gymsystem.gymsystem.repository.ClienteRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AsistenciaService {

    private final AsistenciaRepository asistenciaRepository;
    private final ClienteRepository clienteRepository;
    private final SesionService sesionService;

    @Transactional(readOnly = true)
    public List<Asistencia> getAsistencias(String usernameActual) {

        Usuario administrador = sesionService.obtenerUsuario(
                usernameActual, "ADMIN");

        return asistenciaRepository
                .findByCliente_Usuario_Empresa_IdEmpresaOrderByFechaAsistenciaDesc(
                        administrador.getEmpresa().getIdEmpresa());
    }

    @Transactional(readOnly = true)
    public List<Cliente> getClientesActivos(String usernameActual) {

        Usuario administrador = sesionService.obtenerUsuario(
                usernameActual, "ADMIN");

        return clienteRepository.findByUsuario_Empresa_IdEmpresa(
                administrador.getEmpresa().getIdEmpresa())
                .stream()
                .filter(c -> c.getUsuario().isActivo())
                .filter(c -> c.getUsuario().getRoles().stream()
                        .anyMatch(r -> r.getRol().equals("CLIENTE")))
                .toList();
    }

    @Transactional
    public void registrarAsistencia(Integer idCliente,
            String usernameActual) {

        Usuario administrador = sesionService.obtenerUsuario(
                usernameActual, "ADMIN");

        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cliente no encontrado"));

        Usuario usuarioCliente = cliente.getUsuario();

        if (usuarioCliente.getEmpresa() == null
                || !sesionService.mismaEmpresa(administrador,
                        usuarioCliente.getEmpresa().getIdEmpresa())) {
            throw new IllegalArgumentException(
                    "El cliente no pertenece a su gimnasio");
        }

        if (!usuarioCliente.isActivo()) {
            throw new IllegalArgumentException(
                    "El cliente está inactivo");
        }

        if (usuarioCliente.getRoles().stream()
                .noneMatch(r -> r.getRol().equals("CLIENTE"))) {
            throw new IllegalArgumentException(
                    "El usuario no tiene el rol CLIENTE");
        }

        Asistencia asistencia = new Asistencia();
        asistencia.setCliente(cliente);
        asistencia.setUsuarioRegistro(administrador);
        asistencia.setFechaAsistencia(LocalDateTime.now());

        asistenciaRepository.save(asistencia);
    }
}