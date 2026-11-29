package com.example.demo.controller;

import com.example.demo.dto.EstudianteRequest;
import com.example.demo.dto.EstudianteResponse;
import com.example.demo.service.EstudianteService;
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
@RequestMapping("/api/estudiantes")
@Tag(name = "Controlador de estudiantes", description = "Consulta y gestión de estudiantes")
public class EstudianteController {

    private final EstudianteService estudianteService;

    public EstudianteController(EstudianteService estudianteService) {
        this.estudianteService = estudianteService;
    }

    @Operation(summary = "Listar estudiantes", description = "Solo ADMIN.")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<EstudianteResponse> listar() {
        return estudianteService.listar();
    }

    @Operation(summary = "Buscar estudiante por ID", description = "ADMIN, el propio estudiante o su padre.")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @access.canAccessEstudiante(#id, authentication)")
    public EstudianteResponse buscar(@PathVariable Long id) {
        return estudianteService.buscar(id);
    }

    @Operation(summary = "Estudiantes de un padre", description = "ADMIN o el propio padre.")
    @GetMapping("/padre/{idPadre}")
    @PreAuthorize("hasRole('ADMIN') or @access.isPadreSelf(#idPadre, authentication)")
    public List<EstudianteResponse> listarPorPadre(@PathVariable Long idPadre) {
        return estudianteService.listarPorPadre(idPadre);
    }

    @Operation(summary = "Registrar estudiante")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EstudianteResponse> registrar(@Valid @RequestBody EstudianteRequest request) {
        EstudianteResponse creado = estudianteService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @Operation(summary = "Actualizar estudiante")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public EstudianteResponse actualizar(@PathVariable Long id,
                                         @Valid @RequestBody EstudianteRequest request) {
        return estudianteService.actualizar(id, request);
    }

    @Operation(summary = "Eliminar estudiante")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        estudianteService.eliminar(id);
    }
}
