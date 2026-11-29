package com.example.demo.controller;

import com.example.demo.dto.CuentaRequest;
import com.example.demo.dto.CuentaResponse;
import com.example.demo.service.CuentaService;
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
@RequestMapping("/api/cuentas")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Controlador de cuentas", description = "Administración de cuentas. Solo ADMIN.")

public class CuentaController {

    private final CuentaService cuentaService;

    public CuentaController(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    @Operation(summary = "Listar registros", description = "Obtiene la lista completa de registros disponibles")
    @GetMapping
    public List<CuentaResponse> listar() {
        return cuentaService.listar();
    }

    @Operation(summary = "Buscar por ID", description = "Obtiene los detalles de un registro específico según su identificador")
    @GetMapping("/{id}")
    public CuentaResponse buscar(@PathVariable Long id) {
        return cuentaService.buscar(id);
    }

    @Operation(summary = "Registrar nuevo", description = "Crea y guarda un nuevo registro en el sistema")
    @PostMapping
    public ResponseEntity<CuentaResponse> registrar(
            @Valid @RequestBody CuentaRequest request) {
        CuentaResponse creado = cuentaService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @Operation(summary = "Actualizar registro", description = "Modifica los datos de un registro existente según su identificador")
    @PutMapping("/{id}")
    public CuentaResponse actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CuentaRequest request) {
        return cuentaService.actualizar(id, request);
    }

    @Operation(summary = "Eliminar registro", description = "Elimina o desactiva un registro existente según su identificador")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        cuentaService.eliminar(id);
    }
}
