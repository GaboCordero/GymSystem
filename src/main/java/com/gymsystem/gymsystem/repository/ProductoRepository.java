package com.gymsystem.gymsystem.repository;

import com.gymsystem.gymsystem.domain.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {
    List<Producto> findByIdEmpresa(Integer idEmpresa);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("SELECT p FROM Producto p WHERE p.id_producto = :id")
    java.util.Optional<Producto> findParaActualizar(@org.springframework.data.repository.query.Param("id") Integer id);
}
