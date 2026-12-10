package com.gymsystem.gymsystem.service;

import com.gymsystem.gymsystem.domain.Cliente;
import com.gymsystem.gymsystem.domain.ContratacionNutricional;
import com.gymsystem.gymsystem.domain.PlanNutricional;
import com.gymsystem.gymsystem.domain.Usuario;
import com.gymsystem.gymsystem.repository.ClienteRepository;
import com.gymsystem.gymsystem.repository.ContratacionNutricionalRepository;
import com.gymsystem.gymsystem.repository.PlanNutricionalRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ContratacionNutricionalService {

    private final ContratacionNutricionalRepository contratacionNutricionalRepository;
    private final ClienteRepository clienteRepository;
    private final PlanNutricionalRepository planNutricionalRepository;
    private final SesionService sesionService;

    @Transactional
    public List<ContratacionNutricional> getContrataciones(String usernameActual) {
        Usuario admin = sesionService.obtenerUsuario(usernameActual, "ADMIN");
        contratacionNutricionalRepository.marcarVencidas(LocalDate.now(), admin.getEmpresa().getIdEmpresa());
        return contratacionNutricionalRepository
                .findByCliente_Usuario_Empresa_IdEmpresaOrderByIdContratacionNutricionalDesc(
                        admin.getEmpresa().getIdEmpresa());
    }

    @Transactional
    public ContratacionNutricional getContratacion(Integer idContratacion, String usernameActual) {
        Usuario admin = sesionService.obtenerUsuario(usernameActual, "ADMIN");
        contratacionNutricionalRepository.marcarVencidas(LocalDate.now(), admin.getEmpresa().getIdEmpresa());
        ContratacionNutricional contratacion =
                contratacionNutricionalRepository.findById(idContratacion).orElse(null);

        if (contratacion == null || contratacion.getCliente().getUsuario().getEmpresa() == null
                || !sesionService.mismaEmpresa(
                        admin, contratacion.getCliente().getUsuario().getEmpresa().getIdEmpresa())) {
            return null;
        }

        return contratacion;
    }

    @Transactional(readOnly = true)
    public List<Cliente> getClientesActivos(String usernameActual) {
        Usuario admin = sesionService.obtenerUsuario(usernameActual, "ADMIN");
        return clienteRepository.findByUsuario_Empresa_IdEmpresa(
                admin.getEmpresa().getIdEmpresa())
                .stream()
                .filter(c -> c.getUsuario().isActivo())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PlanNutricional> getPlanesActivos(String usernameActual) {
        Usuario admin = sesionService.obtenerUsuario(usernameActual, "ADMIN");
        return planNutricionalRepository.findByEmpresa_IdEmpresaAndActivoTrueOrderByNombreAsc(
                admin.getEmpresa().getIdEmpresa());
    }

    @Transactional
    public ContratacionNutricional crearContratacion(Integer idCliente, Integer idPlanNutricional,
            LocalDate fechaInicio, String usernameActual) {

        Usuario admin = sesionService.obtenerUsuario(usernameActual, "ADMIN");

        if (idCliente == null || idPlanNutricional == null || fechaInicio == null) {
            throw new IllegalArgumentException("Complete todos los campos obligatorios");
        }

        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));

        if (cliente.getUsuario().getEmpresa() == null || !sesionService.mismaEmpresa(
                admin, cliente.getUsuario().getEmpresa().getIdEmpresa())) {
            throw new IllegalArgumentException("El cliente no pertenece a su gimnasio");
        }

        if (!cliente.getUsuario().isActivo()) {
            throw new IllegalArgumentException("La cuenta del cliente está inactiva");
        }

        PlanNutricional plan = planNutricionalRepository.findById(idPlanNutricional)
                .orElseThrow(() -> new IllegalArgumentException("Plan nutricional no encontrado"));

        if (!sesionService.mismaEmpresa(admin, plan.getEmpresa().getIdEmpresa())) {
            throw new IllegalArgumentException("El plan nutricional no pertenece a su gimnasio");
        }

        if (!plan.isActivo()) {
            throw new IllegalArgumentException("El plan nutricional seleccionado está inactivo");
        }

        int duracionDias = (plan.getDuracionDias() != null && plan.getDuracionDias() > 0)
                ? plan.getDuracionDias()
                : 30;
        BigDecimal precioPlan = (plan.getPrecio() != null)
                ? plan.getPrecio()
                : BigDecimal.ZERO;

        LocalDate fechaFin = fechaInicio.plusDays(duracionDias);
        String estadoInicial = fechaFin.isBefore(LocalDate.now()) ? "VENCIDA" : (precioPlan.signum() == 0 ? "ACTIVA" : "PENDIENTE");

        ContratacionNutricional contratacion = new ContratacionNutricional();
        contratacion.setCliente(cliente);
        contratacion.setPlanNutricional(plan);
        contratacion.setFechaInicio(fechaInicio);
        contratacion.setFechaFin(fechaFin);
        contratacion.setPrecio(precioPlan);
        contratacion.setEstado(estadoInicial);

        return contratacionNutricionalRepository.save(contratacion);
    }
}