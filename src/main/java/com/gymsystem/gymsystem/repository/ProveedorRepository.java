package com.gymsystem.gymsystem.repository;

import com.gymsystem.gymsystem.domain.Proveedor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProveedorRepository extends JpaRepository<Proveedor, Integer> {

    List<Proveedor> findByEmpresa_IdEmpresaOrderByNombreAsc(Integer idEmpresa);

    List<Proveedor> findByEmpresa_IdEmpresaAndActivoTrueOrderByNombreAsc(Integer idEmpresa);

    Proveedor findByEmpresa_IdEmpresaAndNombre(Integer idEmpresa, String nombre);
}