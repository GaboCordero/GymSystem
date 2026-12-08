package com.gymsystem.gymsystem.repository;

import com.gymsystem.gymsystem.domain.ContratacionNutricional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContratacionNutricionalRepository extends JpaRepository<ContratacionNutricional, Integer> {

    List<ContratacionNutricional> findByCliente_Usuario_Empresa_IdEmpresaOrderByIdContratacionNutricionalDesc(
            Integer idEmpresa);

    List<ContratacionNutricional> findByCliente_IdClienteOrderByIdContratacionNutricionalDesc(
            Integer idCliente);
}