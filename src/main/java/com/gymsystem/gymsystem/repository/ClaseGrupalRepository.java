package com.gymsystem.gymsystem.repository;

import com.gymsystem.gymsystem.domain.ClaseGrupal;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClaseGrupalRepository extends JpaRepository<ClaseGrupal, Integer> {

    List<ClaseGrupal> findByEmpresa_IdEmpresaOrderByFechaHoraInicioDesc(Integer idEmpresa);

    List<ClaseGrupal> findByEntrenador_IdUsuarioAndEmpresa_IdEmpresaOrderByFechaHoraInicioAsc(
            Integer idEntrenador, Integer idEmpresa);

    List<ClaseGrupal> findByEmpresa_IdEmpresaAndActivaTrueAndFechaHoraInicioAfterOrderByFechaHoraInicioAsc(
            Integer idEmpresa, LocalDateTime fecha);

    // Bloquea la fila de la clase hasta terminar la transacción (SELECT ... FOR UPDATE)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM ClaseGrupal c WHERE c.idClase = :idClase")
    Optional<ClaseGrupal> findParaActualizar(@Param("idClase") Integer idClase);

    @Query("""
            SELECT COUNT(c) FROM ClaseGrupal c
            WHERE c.entrenador.idUsuario = :idEntrenador
            AND c.activa = true
            AND c.idClase <> :idClase
            AND c.fechaHoraInicio < :fin
            AND c.fechaHoraFin > :inicio
            """)
    long contarTraslapesEntrenador(
            @Param("idEntrenador") Integer idEntrenador,
            @Param("idClase") Integer idClase,
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin);
}