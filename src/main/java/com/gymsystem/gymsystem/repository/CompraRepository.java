package com.gymsystem.gymsystem.repository;

import com.gymsystem.gymsystem.domain.Compra;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompraRepository extends JpaRepository<Compra, Integer> {

    List<Compra> findByEmpresa_IdEmpresaOrderByFechaCompraDesc(Integer idEmpresa);
}