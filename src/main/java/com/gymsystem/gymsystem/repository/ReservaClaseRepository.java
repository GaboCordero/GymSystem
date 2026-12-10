package com.gymsystem.gymsystem.repository;

import com.gymsystem.gymsystem.domain.ReservaClase;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaClaseRepository extends JpaRepository<ReservaClase, Integer> {

    long countByClase_IdClaseAndEstado(Integer idClase, String estado);

    Optional<ReservaClase> findByClase_IdClaseAndCliente_IdCliente(Integer idClase, Integer idCliente);

    @Query("""
            SELECT r FROM ReservaClase r
            WHERE r.cliente.idCliente = :idCliente
            ORDER BY r.clase.fechaHoraInicio DESC
            """)
    List<ReservaClase> findReservasDelCliente(@Param("idCliente") Integer idCliente);

    List<ReservaClase> findByClase_IdClaseAndEstado(Integer idClase, String estado);

    @Query("""
            SELECT r FROM ReservaClase r
            WHERE r.clase.idClase = :idClase
            AND r.estado = 'ACTIVA'
            ORDER BY r.cliente.usuario.nombre, r.cliente.usuario.apellidos
            """)
    List<ReservaClase> findParticipantes(@Param("idClase") Integer idClase);

    // Devuelve pares [idClase, cantidad de reservas activas] de un gimnasio
    @Query("""
            SELECT r.clase.idClase, COUNT(r) FROM ReservaClase r
            WHERE r.clase.empresa.idEmpresa = :idEmpresa
            AND r.estado = 'ACTIVA'
            GROUP BY r.clase.idClase
            """)
    List<Object[]> contarActivasPorClase(@Param("idEmpresa") Integer idEmpresa);

    @Query("""
            SELECT COUNT(r) FROM ReservaClase r
            WHERE r.cliente.idCliente = :idCliente
            AND r.estado = 'ACTIVA'
            AND r.clase.activa = true
            AND r.clase.idClase <> :idClase
            AND r.clase.fechaHoraInicio < :fin
            AND r.clase.fechaHoraFin > :inicio
            """)
    long contarTraslapesCliente(
            @Param("idCliente") Integer idCliente,
            @Param("idClase") Integer idClase,
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin);
}