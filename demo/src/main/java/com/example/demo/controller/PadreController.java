package com.example.demo.controller;

import com.example.demo.dto.PadreRequest;
import com.example.demo.dto.PadreResponse;
import com.example.demo.service.PadreService;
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
@RequestMapping("/api/padres")
@Tag(name = "Controlador de padres", description = "Consulta y gestión de padres o apoderados")
public class PadreController {

    private final PadreService padreService;

    public PadreController(PadreService padreService) {
        this.padreService = padreService;
    }

    @Operation(summary = "Listar padres", description = "Solo ADMIN.")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<PadreResponse> listar() {
        return padreService.listar();
    }

    @Operation(summary = "Buscar padre por ID", description = "ADMIN o el propio padre.")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @access.isPadreSelf(#id, authentication)")
    public PadreResponse buscar(@PathVariable Long id) {
        return padreService.buscar(id);
    }

    @Operation(summary = "Registrar padre")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PadreResponse> registrar(@Valid @RequestBody PadreRequest request) {
        PadreResponse creado = padreService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @Operation(summary = "Actualizar padre")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @access.isPadreSelf(#id, authentication)")
    public PadreResponse actualizar(@PathVariable Long id,
                                    @Valid @RequestBody PadreRequest request) {
        return padreService.actualizar(id, request);
    }

    @Operation(summary = "Eliminar padre")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        padreService.eliminar(id);
    }
}
