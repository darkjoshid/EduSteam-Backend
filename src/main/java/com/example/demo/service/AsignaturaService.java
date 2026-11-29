package com.example.demo.service;

import com.example.demo.dto.AsignaturaRequest;
import com.example.demo.dto.AsignaturaResponse;

import java.util.List;

public interface AsignaturaService {

    List<AsignaturaResponse> listar();

    List<AsignaturaResponse> listarPorTutor(Long idTutor);

    AsignaturaResponse buscar(Long id);

    AsignaturaResponse registrar(AsignaturaRequest request);

    AsignaturaResponse actualizar(Long id, AsignaturaRequest request);

    void eliminar(Long id);
}
