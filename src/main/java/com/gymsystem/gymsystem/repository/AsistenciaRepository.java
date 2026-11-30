package com.gymsystem.gymsystem.repository;

import com.gymsystem.gymsystem.domain.Asistencia;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AsistenciaRepository extends JpaRepository<Asistencia, Integer> {

    List<Asistencia> findByCliente_Usuario_Empresa_IdEmpresaOrderByFechaAsistenciaDesc(
            Integer idEmpresa);

}