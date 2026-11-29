package com.example.demo.service;

import com.example.demo.dto.AuditoriaResponse;

import java.util.List;

public interface AuditoriaService {

    List<AuditoriaResponse> listar();

    AuditoriaResponse buscar(Long id);

    void registrarEvento(String metodo, String entidad, Long idEntidad);
}
