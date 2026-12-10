package com.gymsystem.gymsystem.repository;

import com.gymsystem.gymsystem.domain.PagoNutricional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoNutricionalRepository extends JpaRepository<PagoNutricional, Integer> {

    List<PagoNutricional> findByContratacionNutricional_IdContratacionNutricionalOrderByFechaPagoDesc(
            Integer idContratacionNutricional);

    List<PagoNutricional> findByContratacionNutricional_Cliente_Usuario_Empresa_IdEmpresaOrderByFechaPagoDesc(
            Integer idEmpresa);
}