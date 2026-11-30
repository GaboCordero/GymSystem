package com.gymsystem.gymsystem.repository;

import com.gymsystem.gymsystem.domain.Asistencia;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AsistenciaRepository extends JpaRepository<Asistencia, Integer> {

    List<Asistencia> findByCliente_Usuario_Empresa_IdEmpresaOrderByFechaAsistenciaDesc(
            Integer idEmpresa);

    List<Asistencia> findByCliente_Usuario_IdUsuarioAndCliente_Usuario_Empresa_IdEmpresaOrderByFechaAsistenciaDesc(
            Integer idUsuario, Integer idEmpresa);

    List<Asistencia> findTop5ByCliente_Usuario_Empresa_IdEmpresaOrderByFechaAsistenciaDesc(
            Integer idEmpresa);

    @Query("""
            SELECT COUNT(a) FROM Asistencia a
            WHERE a.cliente.usuario.empresa.idEmpresa = :idEmpresa
            AND a.fechaAsistencia >= :inicio
            AND a.fechaAsistencia < :fin
            """)
    long contarAsistencias(
            @Param("idEmpresa") Integer idEmpresa,
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin);
}