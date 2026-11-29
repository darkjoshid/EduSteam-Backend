package com.example.demo.service;

import com.example.demo.dto.RolRequest;
import com.example.demo.dto.RolResponse;

import java.util.List;

public interface RolService {

    List<RolResponse> listar();

    RolResponse buscar(Long id);

    RolResponse registrar(RolRequest request);

    RolResponse actualizar(Long id, RolRequest request);

    void eliminar(Long id);
}
