package com.example.demo.service;

import com.example.demo.dto.CuentaRequest;
import com.example.demo.dto.CuentaResponse;

import java.util.List;

public interface CuentaService {

    List<CuentaResponse> listar();

    CuentaResponse buscar(Long id);

    CuentaResponse registrar(CuentaRequest request);

    CuentaResponse actualizar(Long id, CuentaRequest request);

    void eliminar(Long id);
}
