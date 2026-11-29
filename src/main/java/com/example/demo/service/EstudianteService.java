package com.example.demo.service;

import com.example.demo.dto.EstudianteRequest;
import com.example.demo.dto.EstudianteResponse;

import java.util.List;

public interface EstudianteService {

    List<EstudianteResponse> listar();

    List<EstudianteResponse> listarPorPadre(Long idPadre);

    EstudianteResponse buscar(Long id);

    EstudianteResponse registrar(EstudianteRequest request);

    EstudianteResponse actualizar(Long id, EstudianteRequest request);

    void eliminar(Long id);
}
