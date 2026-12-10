package com.gymsystem.gymsystem.service;

import com.gymsystem.gymsystem.domain.Empresa;
import com.gymsystem.gymsystem.repository.EmpresaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmpresaService {

    private final EmpresaRepository empresaRepository;

    @Transactional(readOnly = true)
    public List<Empresa> getEmpresas() {
        return empresaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Empresa getEmpresa(Empresa empresa) {
        return empresaRepository.findById(
                empresa.getIdEmpresa()).orElse(null);
    }

    @Transactional
    public void save(Empresa empresa) {

        String nombre = empresa.getNombre();

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "Complete los campos obligatorios");
        }

        nombre = nombre.strip();

        boolean duplicada = empresa.getIdEmpresa() == null
                ? empresaRepository.existsByNombreIgnoreCase(nombre)
                : empresaRepository.existsByNombreIgnoreCaseAndIdEmpresaNot(
                        nombre, empresa.getIdEmpresa());

        if (duplicada) {
            throw new IllegalArgumentException(
                    "Ya existe una empresa con ese nombre");
        }

        empresa.setNombre(nombre);
        empresaRepository.save(empresa);
    }

}
