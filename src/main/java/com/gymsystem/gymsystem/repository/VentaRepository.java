package com.gymsystem.gymsystem.repository;

import com.gymsystem.gymsystem.domain.Venta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VentaRepository extends JpaRepository<Venta, Integer> {

    @org.springframework.data.jpa.repository.Query("SELECT v FROM Venta v WHERE v.id_empresa = :idEmpresa ORDER BY v.fecha DESC")
    java.util.List<Venta> findVentasEmpresa(@org.springframework.data.repository.query.Param("idEmpresa") Integer idEmpresa);
}