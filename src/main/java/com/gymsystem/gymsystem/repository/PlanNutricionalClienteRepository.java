package com.gymsystem.gymsystem.repository;

import com.gymsystem.gymsystem.domain.PlanNutricionalCliente;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanNutricionalClienteRepository extends JpaRepository<PlanNutricionalCliente, Integer> {

    List<PlanNutricionalCliente> findByPlanNutricional_Empresa_IdEmpresaOrderByIdPlanNutricionalClienteDesc(
            Integer idEmpresa);

    List<PlanNutricionalCliente> findByCliente_IdClienteAndActivaTrue(Integer idCliente);

    PlanNutricionalCliente findFirstByCliente_Usuario_IdUsuarioAndActivaTrueOrderByIdPlanNutricionalClienteDesc(
            Integer idUsuario);
}