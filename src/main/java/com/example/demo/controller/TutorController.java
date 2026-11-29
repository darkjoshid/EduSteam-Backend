package com.example.demo.controller;

import com.example.demo.dto.AsignaturaResponse;
import com.example.demo.dto.TutorRequest;
import com.example.demo.dto.TutorResponse;
import com.example.demo.service.AsignaturaService;
import com.example.demo.service.TutorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tutores")
@Tag(name = "Controlador de tutores", description = "Consulta y gestión de tutores y sus asignaturas")
public class TutorController {

    private final TutorService tutorService;
    private final AsignaturaService asignaturaService;

    public TutorController(TutorService tutorService, AsignaturaService asignaturaService) {
        this.tutorService = tutorService;
        this.asignaturaService = asignaturaService;
    }

    @Operation(summary = "Listar tutores", description = "Lista los tutores activos con sus asignaturas.")
    @GetMapping
    public List<TutorResponse> listar() {
        return tutorService.listar();
    }

    @Operation(summary = "Listar tutores paginados", description = "Paginación para el catálogo de tutores.")
    @GetMapping("/paginado")
    public Page<TutorResponse> listarPaginado(@RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        int limite = Math.min(Math.max(size, 1), 50);
        return tutorService.listarPaginado(PageRequest.of(Math.max(page, 0), limite, Sort.by("idTutor")));
    }

    @Operation(summary = "Buscar tutores", description = "Filtra por materia y nivel académico.")
    @GetMapping("/buscar")
    public List<TutorResponse> buscar(@RequestParam(required = false) String materia,
                                      @RequestParam(required = false) Integer nivel) {
        return tutorService.buscar(materia, nivel);
    }

    @Operation(summary = "Buscar tutor por ID")
    @GetMapping("/{id}")
    public TutorResponse buscar(@PathVariable Long id) {
        return tutorService.buscar(id);
    }

    @Operation(summary = "Asignaturas de un tutor")
    @GetMapping("/{id}/asignaturas")
    public List<AsignaturaResponse> asignaturas(@PathVariable Long id) {
        return asignaturaService.listarPorTutor(id);
    }

    @Operation(summary = "Registrar tutor")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TutorResponse> registrar(@Valid @RequestBody TutorRequest request) {
        TutorResponse creado = tutorService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @Operation(summary = "Actualizar tutor")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @access.isTutorSelf(#id, authentication)")
    public TutorResponse actualizar(@PathVariable Long id,
                                    @Valid @RequestBody TutorRequest request) {
        return tutorService.actualizar(id, request);
    }

    @Operation(summary = "Eliminar tutor")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        tutorService.eliminar(id);
    }
}
