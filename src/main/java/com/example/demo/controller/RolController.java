package com.example.demo.controller;

import com.example.demo.dto.RolRequest;
import com.example.demo.dto.RolResponse;
import com.example.demo.service.RolService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Controlador de roles", description = "Administración de roles. Solo ADMIN.")

public class RolController {

    private final RolService rolService;

    public RolController(RolService rolService) {
        this.rolService = rolService;
    }

    @Operation(summary = "Listar registros", description = "Obtiene la lista completa de registros disponibles")
    @GetMapping
    public List<RolResponse> listar() {
        return rolService.listar();
    }

    @Operation(summary = "Buscar por ID", description = "Obtiene los detalles de un registro específico según su identificador")
    @GetMapping("/{id}")
    public RolResponse buscar(@PathVariable Long id) {
        return rolService.buscar(id);
    }

    @Operation(summary = "Registrar nuevo", description = "Crea y guarda un nuevo registro en el sistema")
    @PostMapping
    public ResponseEntity<RolResponse> registrar(
            @Valid @RequestBody RolRequest request) {
        RolResponse creado = rolService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @Operation(summary = "Actualizar registro", description = "Modifica los datos de un registro existente según su identificador")
    @PutMapping("/{id}")
    public RolResponse actualizar(
            @PathVariable Long id,
            @Valid @RequestBody RolRequest request) {
        return rolService.actualizar(id, request);
    }

    @Operation(summary = "Eliminar registro", description = "Elimina o desactiva un registro existente según su identificador")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        rolService.eliminar(id);
    }
}
