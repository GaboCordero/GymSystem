package com.gymsystem.gymsystem.repository;

import com.gymsystem.gymsystem.domain.ContratacionNutricional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContratacionNutricionalRepository extends JpaRepository<ContratacionNutricional, Integer> {

    List<ContratacionNutricional> findByCliente_Usuario_Empresa_IdEmpresaOrderByIdContratacionNutricionalDesc(
            Integer idEmpresa);

    @org.springframework.data.jpa.repository.Modifying(clearAutomatically = true)
    @org.springframework.data.jpa.repository.Query("UPDATE ContratacionNutricional c SET c.estado = 'VENCIDA' WHERE c.estado <> 'VENCIDA' AND c.fechaFin < :hoy AND c.cliente.idCliente IN (SELECT cl.idCliente FROM Cliente cl WHERE cl.usuario.empresa.idEmpresa = :idEmpresa)")
    int marcarVencidas(@org.springframework.data.repository.query.Param("hoy") java.time.LocalDate hoy,
            @org.springframework.data.repository.query.Param("idEmpresa") Integer idEmpresa);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("SELECT c FROM ContratacionNutricional c WHERE c.idContratacionNutricional = :id")
    java.util.Optional<ContratacionNutricional> findParaActualizar(
            @org.springframework.data.repository.query.Param("id") Integer id);

    List<ContratacionNutricional> findByCliente_IdClienteOrderByIdContratacionNutricionalDesc(
            Integer idCliente);
}