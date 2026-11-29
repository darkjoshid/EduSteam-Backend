package com.example.demo.controller;

import com.example.demo.dto.AuditoriaResponse;
import com.example.demo.service.AuditoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/auditorias")
@Tag(name = "Controlador de auditoría", description = "Consulta de eventos de auditoría. Solo administradores; los eventos son inmutables.")
@PreAuthorize("hasRole('ADMIN')")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    public AuditoriaController(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @Operation(summary = "Listar eventos", description = "Devuelve los eventos activos de auditoría.")
    @GetMapping
    public List<AuditoriaResponse> listar() {
        return auditoriaService.listar();
    }

    @Operation(summary = "Buscar evento", description = "Devuelve un evento de auditoría por su identificador.")
    @GetMapping("/{id}")
    public AuditoriaResponse buscar(@PathVariable Long id) {
        return auditoriaService.buscar(id);
    }
}
