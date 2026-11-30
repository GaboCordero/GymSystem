package com.gymsystem.gymsystem.service;

import com.gymsystem.gymsystem.domain.Usuario;
import com.gymsystem.gymsystem.repository.AsistenciaRepository;
import com.gymsystem.gymsystem.repository.ClienteRepository;
import com.gymsystem.gymsystem.repository.MembresiaRepository;
import com.gymsystem.gymsystem.repository.PagoRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ClienteRepository clienteRepository;
    private final MembresiaRepository membresiaRepository;
    private final PagoRepository pagoRepository;
    private final AsistenciaRepository asistenciaRepository;
    private final SesionService sesionService;

    @Transactional(readOnly = true)
    public Map<String, Object> getDashboard(String usernameActual) {

        Usuario administrador = sesionService.obtenerUsuario(
                usernameActual, "ADMIN");

        Integer idEmpresa = administrador.getEmpresa().getIdEmpresa();

        LocalDate hoy = LocalDate.now();
        LocalDate inicioMes = hoy.withDayOfMonth(1);

        Map<String, Object> datos = new HashMap<>();

        datos.put("empresa", administrador.getEmpresa());

        datos.put("totalClientes",
                clienteRepository.countByUsuario_Empresa_IdEmpresa(idEmpresa));

        datos.put("clientesActivos",
                clienteRepository.countByUsuario_Empresa_IdEmpresaAndUsuario_ActivoTrue(
                        idEmpresa));

        datos.put("membresiasVigentes",
                membresiaRepository.contarVigentes(idEmpresa, hoy));

        datos.put("ingresosMes",
                getIngresos(idEmpresa,
                        inicioMes.atStartOfDay(),
                        inicioMes.plusMonths(1).atStartOfDay()));

        datos.put("asistenciasHoy",
                asistenciaRepository.contarAsistencias(idEmpresa,
                        hoy.atStartOfDay(),
                        hoy.plusDays(1).atStartOfDay()));

        datos.put("asistenciasMes",
                asistenciaRepository.contarAsistencias(idEmpresa,
                        inicioMes.atStartOfDay(),
                        inicioMes.plusMonths(1).atStartOfDay()));

        datos.put("ultimasAsistencias",
                asistenciaRepository
                        .findTop5ByCliente_Usuario_Empresa_IdEmpresaOrderByFechaAsistenciaDesc(
                                idEmpresa));

        datos.put("asistenciasSemana",
                getAsistenciasSemana(idEmpresa, hoy));

        datos.put("ingresosHistoricos",
                getIngresosHistoricos(idEmpresa, inicioMes));

        return datos;
    }

    private BigDecimal getIngresos(Integer idEmpresa,
            LocalDateTime inicio, LocalDateTime fin) {

        BigDecimal total = pagoRepository.sumarIngresos(
                idEmpresa, inicio, fin);

        return total == null ? BigDecimal.ZERO : total;
    }

    private List<Map<String, Object>> getAsistenciasSemana(
            Integer idEmpresa, LocalDate hoy) {

        List<Map<String, Object>> datos = new ArrayList<>();

        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM");

        long maximo = 0;

        for (int i = 6; i >= 0; i--) {

            LocalDate fecha = hoy.minusDays(i);

            long total = asistenciaRepository.contarAsistencias(
                    idEmpresa,
                    fecha.atStartOfDay(),
                    fecha.plusDays(1).atStartOfDay());

            Map<String, Object> dia = new HashMap<>();

            dia.put("fecha", fecha.format(formato));
            dia.put("total", total);

            datos.add(dia);

            maximo = Math.max(maximo, total);
        }

        for (Map<String, Object> dia : datos) {

            long total = (Long) dia.get("total");

            double porcentaje = maximo == 0
                    ? 0 : total * 100.0 / maximo;

            dia.put("porcentaje", Math.round(porcentaje));
        }

        return datos;
    }

    private List<Map<String, Object>> getIngresosHistoricos(
            Integer idEmpresa, LocalDate inicioMes) {

        List<Map<String, Object>> datos = new ArrayList<>();

        DateTimeFormatter formato = DateTimeFormatter.ofPattern("MM/yyyy");

        BigDecimal maximo = BigDecimal.ZERO;

        for (int i = 5; i >= 0; i--) {

            LocalDate mes = inicioMes.minusMonths(i);

            BigDecimal total = getIngresos(idEmpresa,
                    mes.atStartOfDay(),
                    mes.plusMonths(1).atStartOfDay());

            Map<String, Object> registro = new HashMap<>();

            registro.put("mes", mes.format(formato));
            registro.put("total", total);

            datos.add(registro);

            maximo = maximo.max(total);
        }

        for (Map<String, Object> registro : datos) {

            BigDecimal total = (BigDecimal) registro.get("total");

            int porcentaje = maximo.signum() == 0
                    ? 0
                    : total.multiply(BigDecimal.valueOf(100))
                            .divide(maximo, 0, RoundingMode.HALF_UP)
                            .intValue();

            registro.put("porcentaje", porcentaje);
        }

        return datos;
    }
}