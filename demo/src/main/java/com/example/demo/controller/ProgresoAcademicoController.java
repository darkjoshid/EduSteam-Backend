package com.example.demo.controller;

import com.example.demo.dto.ProgresoAcademicoRequest;
import com.example.demo.dto.ProgresoAcademicoResponse;
import com.example.demo.service.ProgresoAcademicoService;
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
@RequestMapping("/api/progresos-academicos")
@Tag(name = "Controlador de progreso académico", description = "Consulta y registro del avance académico")
public class ProgresoAcademicoController {

    private final ProgresoAcademicoService progresoAcademicoService;

    public ProgresoAcademicoController(ProgresoAcademicoService progresoAcademicoService) {
        this.progresoAcademicoService = progresoAcademicoService;
    }

    @Operation(summary = "Listar todos los progresos", description = "Solo ADMIN.")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<ProgresoAcademicoResponse> listar() {
        return progresoAcademicoService.listar();
    }

    @Operation(summary = "Progreso de un estudiante", description = "ADMIN, el estudiante, su padre o su tutor.")
    @GetMapping("/estudiante/{idEstudiante}")
    @PreAuthorize("hasRole('ADMIN') or @access.canAccessEstudiante(#idEstudiante, authentication)")
    public List<ProgresoAcademicoResponse> porEstudiante(@PathVariable Long idEstudiante) {
        return progresoAcademicoService.listarPorEstudiante(idEstudiante);
    }

    @Operation(summary = "Buscar progreso por ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @access.canAccessProgreso(#id, authentication)")
    public ProgresoAcademicoResponse buscar(@PathVariable Long id) {
        return progresoAcademicoService.buscar(id);
    }

    @Operation(summary = "Registrar progreso", description = "ADMIN o el tutor de la asignatura.")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or @access.canManageProgress(#request.idAsignatura, authentication)")
    public ResponseEntity<ProgresoAcademicoResponse> registrar(@Valid @RequestBody ProgresoAcademicoRequest request) {
        ProgresoAcademicoResponse creado = progresoAcademicoService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @Operation(summary = "Actualizar progreso", description = "ADMIN o el tutor de la asignatura.")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @access.canManageProgress(#request.idAsignatura, authentication)")
    public ProgresoAcademicoResponse actualizar(@PathVariable Long id,
                                                @Valid @RequestBody ProgresoAcademicoRequest request) {
        return progresoAcademicoService.actualizar(id, request);
    }

    @Operation(summary = "Eliminar progreso", description = "Solo ADMIN.")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        progresoAcademicoService.eliminar(id);
    }
}
