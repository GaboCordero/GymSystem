package com.gymsystem.gymsystem.service;

import com.gymsystem.gymsystem.domain.PlanNutricional;
import com.gymsystem.gymsystem.domain.Usuario;
import com.gymsystem.gymsystem.repository.PlanNutricionalRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PlanNutricionalService {

    private final PlanNutricionalRepository planNutricionalRepository;
    private final SesionService sesionService;

    @Transactional(readOnly = true)
    public List<PlanNutricional> getPlanesNutricionales(String usernameActual) {
        Usuario entrenador = sesionService.obtenerUsuario(usernameActual, "ENTRENADOR");
        return planNutricionalRepository.findByEmpresa_IdEmpresaOrderByNombreAsc(
                entrenador.getEmpresa().getIdEmpresa());
    }

    @Transactional(readOnly = true)
    public List<PlanNutricional> getPlanesNutricionalesActivos(String usernameActual) {
        Usuario entrenador = sesionService.obtenerUsuario(usernameActual, "ENTRENADOR");
        return planNutricionalRepository.findByEmpresa_IdEmpresaAndActivoTrueOrderByNombreAsc(
                entrenador.getEmpresa().getIdEmpresa());
    }

    @Transactional(readOnly = true)
    public PlanNutricional getPlanNutricional(Integer idPlanNutricional, String usernameActual) {

        Usuario entrenador = sesionService.obtenerUsuario(usernameActual, "ENTRENADOR");

        PlanNutricional plan = planNutricionalRepository.findById(idPlanNutricional).orElse(null);

        if (plan == null || !sesionService.mismaEmpresa(
                entrenador, plan.getEmpresa().getIdEmpresa())) {
            return null;
        }

        return plan;
    }

    @Transactional
    public PlanNutricional guardar(PlanNutricional datos, String usernameActual) {

        Usuario entrenador = sesionService.obtenerUsuario(usernameActual, "ENTRENADOR");
        Integer idEmpresa = entrenador.getEmpresa().getIdEmpresa();

        validarDatos(datos);

        PlanNutricional plan;

        if (datos.getIdPlanNutricional() == null) {
            plan = new PlanNutricional();
            plan.setEmpresa(entrenador.getEmpresa());
            plan.setActivo(true);
        } else {
            plan = planNutricionalRepository.findById(datos.getIdPlanNutricional())
                    .orElseThrow(() -> new IllegalArgumentException("Plan nutricional no encontrado"));

            if (!sesionService.mismaEmpresa(entrenador, plan.getEmpresa().getIdEmpresa())) {
                throw new IllegalArgumentException("El plan nutricional no pertenece a su gimnasio");
            }
        }

        String nombre = datos.getNombre().trim();

        PlanNutricional repetido = planNutricionalRepository
                .findByEmpresa_IdEmpresaAndNombre(idEmpresa, nombre);

        if (repetido != null && !repetido.getIdPlanNutricional().equals(plan.getIdPlanNutricional())) {
            throw new IllegalArgumentException("Ya existe un plan nutricional con ese nombre");
        }

        plan.setNombre(nombre);
        plan.setObjetivo(datos.getObjetivo());
        plan.setDescripcion(datos.getDescripcion());
        plan.setDuracionDias(datos.getDuracionDias() != null ? datos.getDuracionDias() : 30);
        plan.setPrecio(datos.getPrecio() != null ? datos.getPrecio() : BigDecimal.ZERO);

        return planNutricionalRepository.save(plan);
    }

    @Transactional
    public void cambiarEstado(Integer idPlanNutricional, String usernameActual) {

        PlanNutricional plan = getPlanNutricional(idPlanNutricional, usernameActual);

        if (plan == null) {
            throw new IllegalArgumentException("Plan nutricional no encontrado");
        }

        plan.setActivo(!plan.isActivo());
        planNutricionalRepository.save(plan);
    }

    private void validarDatos(PlanNutricional plan) {

        if (plan.getNombre() == null || plan.getNombre().isBlank()) {
            throw new IllegalArgumentException("Complete los campos obligatorios");
        }

        if (plan.getDuracionDias() != null && (plan.getDuracionDias() < 1 || plan.getDuracionDias() > 3650)) {
            throw new IllegalArgumentException("La duración debe estar entre 1 y 3650 días");
        }

        if (plan.getPrecio() != null && (plan.getPrecio().compareTo(BigDecimal.ZERO) < 0 || plan.getPrecio().scale() > 2 || plan.getPrecio().compareTo(new BigDecimal("99999999.99")) > 0)) {
            throw new IllegalArgumentException("El precio no es válido");
        }

        if (plan.getNombre().trim().length() > 100
                || (plan.getObjetivo() != null && plan.getObjetivo().length() > 100)
                || (plan.getDescripcion() != null && plan.getDescripcion().length() > 255)) {
            throw new IllegalArgumentException("Uno o más campos superan la longitud permitida");
        }
    }
}