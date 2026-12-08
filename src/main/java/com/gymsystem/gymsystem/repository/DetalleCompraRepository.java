package com.gymsystem.gymsystem.repository;

import com.gymsystem.gymsystem.domain.DetalleCompra;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetalleCompraRepository extends JpaRepository<DetalleCompra, Integer> {

    List<DetalleCompra> findByCompra_IdCompraOrderByIdDetalleCompraAsc(Integer idCompra);
}