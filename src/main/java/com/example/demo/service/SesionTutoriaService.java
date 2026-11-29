package com.example.demo.service;

import com.example.demo.dto.SesionTutoriaRequest;
import com.example.demo.dto.SesionTutoriaResponse;
import com.example.demo.entity.EstadoSesion;

import java.util.List;

public interface SesionTutoriaService {

    List<SesionTutoriaResponse> listar();

    List<SesionTutoriaResponse> listarPorEstudiante(Long idEstudiante);

    List<SesionTutoriaResponse> listarPorTutor(Long idTutor);

    List<SesionTutoriaResponse> listarPorPadre(Long idPadre);

    List<SesionTutoriaResponse> listarMias(String username);

    SesionTutoriaResponse buscar(Long id);

    SesionTutoriaResponse registrar(SesionTutoriaRequest request);

    SesionTutoriaResponse actualizar(Long id, SesionTutoriaRequest request);

    SesionTutoriaResponse cambiarEstado(Long id, EstadoSesion estadoSesion);

    void eliminar(Long id);
}
