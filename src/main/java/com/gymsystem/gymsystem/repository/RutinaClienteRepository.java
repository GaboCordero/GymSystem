package com.gymsystem.gymsystem.repository;

import com.gymsystem.gymsystem.domain.RutinaCliente;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RutinaClienteRepository extends JpaRepository<RutinaCliente, Integer> {

    List<RutinaCliente> findByRutina_Empresa_IdEmpresaOrderByIdRutinaClienteDesc(Integer idEmpresa);

    List<RutinaCliente> findByCliente_IdClienteAndActivaTrue(Integer idCliente);

    RutinaCliente findFirstByCliente_Usuario_IdUsuarioAndActivaTrueOrderByIdRutinaClienteDesc(Integer idUsuario);

    @Query("""
            SELECT rc FROM RutinaCliente rc
            WHERE rc.entrenador.idUsuario = :idEntrenador
            AND rc.rutina.empresa.idEmpresa = :idEmpresa
            AND rc.cliente.usuario.empresa.idEmpresa = :idEmpresa
            AND rc.cliente.usuario.activo = true
            AND rc.activa = true
            ORDER BY rc.cliente.usuario.nombre, rc.cliente.usuario.apellidos
            """)
    List<RutinaCliente> findClientesAsignados(
            @Param("idEntrenador") Integer idEntrenador,
            @Param("idEmpresa") Integer idEmpresa);
}