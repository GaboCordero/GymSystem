package com.gymsystem.gymsystem.repository;

import com.gymsystem.gymsystem.domain.PlanNutricional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanNutricionalRepository extends JpaRepository<PlanNutricional, Integer> {

    List<PlanNutricional> findByEmpresa_IdEmpresaOrderByNombreAsc(Integer idEmpresa);

    List<PlanNutricional> findByEmpresa_IdEmpresaAndActivoTrueOrderByNombreAsc(Integer idEmpresa);

    PlanNutricional findByEmpresa_IdEmpresaAndNombre(Integer idEmpresa, String nombre);
}