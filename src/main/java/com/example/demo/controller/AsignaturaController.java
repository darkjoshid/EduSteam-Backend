package com.example.demo.controller;

import com.example.demo.dto.AsignaturaRequest;
import com.example.demo.dto.AsignaturaResponse;
import com.example.demo.service.AsignaturaService;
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
@RequestMapping("/api/asignaturas")
@Tag(name = "Controlador de asignaturas", description = "Consulta y gestión de asignaturas")
public class AsignaturaController {

    private final AsignaturaService asignaturaService;

    public AsignaturaController(AsignaturaService asignaturaService) {
        this.asignaturaService = asignaturaService;
    }

    @Operation(summary = "Listar asignaturas")
    @GetMapping
    public List<AsignaturaResponse> listar() {
        return asignaturaService.listar();
    }

    @Operation(summary = "Asignaturas de un tutor")
    @GetMapping("/tutor/{idTutor}")
    public List<AsignaturaResponse> listarPorTutor(@PathVariable Long idTutor) {
        return asignaturaService.listarPorTutor(idTutor);
    }

    @Operation(summary = "Buscar asignatura por ID")
    @GetMapping("/{id}")
    public AsignaturaResponse buscar(@PathVariable Long id) {
        return asignaturaService.buscar(id);
    }

    @Operation(summary = "Registrar asignatura", description = "ADMIN o el tutor dueño del perfil.")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or @access.isTutorId(#request.idTutor, authentication)")
    public ResponseEntity<AsignaturaResponse> registrar(@Valid @RequestBody AsignaturaRequest request) {
        AsignaturaResponse creado = asignaturaService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @Operation(summary = "Actualizar asignatura", description = "ADMIN o el tutor de la asignatura.")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @access.isTutorOfSubject(#id, authentication)")
    public AsignaturaResponse actualizar(@PathVariable Long id,
                                         @Valid @RequestBody AsignaturaRequest request) {
        return asignaturaService.actualizar(id, request);
    }

    @Operation(summary = "Eliminar asignatura", description = "ADMIN o el tutor de la asignatura.")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @access.isTutorOfSubject(#id, authentication)")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        asignaturaService.eliminar(id);
    }
}
