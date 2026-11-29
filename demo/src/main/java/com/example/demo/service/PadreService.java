package com.example.demo.service;

import com.example.demo.dto.PadreRequest;
import com.example.demo.dto.PadreResponse;

import java.util.List;

public interface PadreService {

    List<PadreResponse> listar();

    PadreResponse buscar(Long id);

    PadreResponse registrar(PadreRequest request);

    PadreResponse actualizar(Long id, PadreRequest request);

    void eliminar(Long id);
}
