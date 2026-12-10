package com.gymsystem.gymsystem.service;

import com.gymsystem.gymsystem.domain.Usuario;
import com.gymsystem.gymsystem.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SesionService {

    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public Usuario obtenerUsuario(String username, String rol) {

        Usuario usuario = usuarioRepository.findByUsername(username);

        if (usuario == null
                || !usuario.isActivo()
                || usuario.getEmpresa() == null
                || !usuario.getEmpresa().isActivo()
                || usuario.getRoles().stream()
                        .noneMatch(r -> r.getRol().equals(rol))) {
            throw new AccessDeniedException("Acceso no autorizado");
        }

        return usuario;
    }

    @Transactional(readOnly = true)
    public Usuario obtenerUsuarioComercial(String username) {
        Usuario usuario = usuarioRepository.findByUsername(username);
        if (usuario == null || !usuario.isActivo()) {
            throw new AccessDeniedException("Acceso no autorizado");
        }
        if (esSuperAdmin(usuario)) {
            return usuario;
        }
        return obtenerUsuario(username, "ADMIN");
    }

    public boolean esSuperAdmin(Usuario usuario) {
        return usuario.getRoles().stream().anyMatch(r -> "SUPERADMIN".equals(r.getRol()));
    }

    public boolean mismaEmpresa(Usuario usuario, Integer idEmpresa) {
        return idEmpresa != null
                && usuario.getEmpresa().getIdEmpresa().equals(idEmpresa);
    }
}