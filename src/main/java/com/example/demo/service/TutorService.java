package com.example.demo.service;

import com.example.demo.dto.TutorRequest;
import com.example.demo.dto.TutorResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TutorService {

    List<TutorResponse> listar();

    Page<TutorResponse> listarPaginado(Pageable pageable);

    List<TutorResponse> buscar(String materia, Integer nivel);

    TutorResponse buscar(Long id);

    TutorResponse registrar(TutorRequest request);

    TutorResponse actualizar(Long id, TutorRequest request);

    void eliminar(Long id);
}
