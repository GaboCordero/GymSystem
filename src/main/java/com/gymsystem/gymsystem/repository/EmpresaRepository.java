package com.gymsystem.gymsystem.repository;

import com.gymsystem.gymsystem.domain.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpresaRepository extends JpaRepository<Empresa, Integer> {

    boolean existsByIdEmpresaAndActivoTrue(Integer idEmpresa);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdEmpresaNot(
            String nombre, Integer idEmpresa);

}