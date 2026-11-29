package com.example.demo.service;

import com.example.demo.dto.ProgresoAcademicoRequest;
import com.example.demo.dto.ProgresoAcademicoResponse;

import java.util.List;

public interface ProgresoAcademicoService {

    List<ProgresoAcademicoResponse> listar();

    List<ProgresoAcademicoResponse> listarPorEstudiante(Long idEstudiante);

    ProgresoAcademicoResponse buscar(Long id);

    ProgresoAcademicoResponse registrar(ProgresoAcademicoRequest request);

    ProgresoAcademicoResponse actualizar(Long id, ProgresoAcademicoRequest request);

    void eliminar(Long id);
}
