package com.example.demo.controller;

import com.example.demo.dto.EstadoSesionRequest;
import com.example.demo.dto.SesionTutoriaRequest;
import com.example.demo.dto.SesionTutoriaResponse;
import com.example.demo.dto.DisponibilidadTutorResponse;
import com.example.demo.service.SesionTutoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sesiones-tutoria")
@Tag(name = "Controlador de sesiones de tutoría", description = "Reserva y ciclo de vida de las sesiones")
public class SesionTutoriaController {

    private final SesionTutoriaService sesionTutoriaService;

    public SesionTutoriaController(SesionTutoriaService sesionTutoriaService) {
        this.sesionTutoriaService = sesionTutoriaService;
    }

    @Operation(summary = "Listar todas las sesiones", description = "Solo ADMIN.")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<SesionTutoriaResponse> listar() {
        return sesionTutoriaService.listar();
    }

    @Operation(summary = "Mis sesiones", description = "Sesiones del usuario autenticado según su rol.")
    @GetMapping("/mias")
    public List<SesionTutoriaResponse> mias(Authentication authentication) {
        return sesionTutoriaService.listarMias(authentication.getName());
    }

    @Operation(summary = "Sesiones de un estudiante", description = "ADMIN, el estudiante o su padre.")
    @GetMapping("/estudiante/{idEstudiante}")
    @PreAuthorize("hasRole('ADMIN') or @access.canAccessEstudiante(#idEstudiante, authentication)")
    public List<SesionTutoriaResponse> porEstudiante(@PathVariable Long idEstudiante) {
        return sesionTutoriaService.listarPorEstudiante(idEstudiante);
    }

    @Operation(summary = "Consultar disponibilidad de un tutor", description = "Devuelve únicamente fechas y horas ocupadas, sin datos de estudiantes.")
    @GetMapping("/disponibilidad/tutor/{idTutor}")
    @PreAuthorize("hasAnyRole('ADMIN','ESTUDIANTE','PADRE')")
    public List<DisponibilidadTutorResponse> disponibilidadTutor(@PathVariable Long idTutor) {
        return sesionTutoriaService.listarPorTutor(idTutor).stream()
                .filter(s -> s.getEstadoSesion() != com.example.demo.entity.EstadoSesion.CANCELADA)
                .map(s -> new DisponibilidadTutorResponse(s.getFechaSesion(), s.getHoraInicio(), s.getHoraFin()))
                .toList();
    }

    @Operation(summary = "Sesiones de un tutor", description = "ADMIN o el propio tutor.")
    @GetMapping("/tutor/{idTutor}")
    @PreAuthorize("hasRole('ADMIN') or @access.isTutorSelf(#idTutor, authentication)")
    public List<SesionTutoriaResponse> porTutor(@PathVariable Long idTutor) {
        return sesionTutoriaService.listarPorTutor(idTutor);
    }

    @Operation(summary = "Sesiones de los hijos de un padre", description = "ADMIN o el propio padre.")
    @GetMapping("/padre/{idPadre}")
    @PreAuthorize("hasRole('ADMIN') or @access.isPadreSelf(#idPadre, authentication)")
    public List<SesionTutoriaResponse> porPadre(@PathVariable Long idPadre) {
        return sesionTutoriaService.listarPorPadre(idPadre);
    }

    @Operation(summary = "Buscar sesión por ID", description = "Participantes de la sesión o ADMIN.")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @access.canAccessSesion(#id, authentication)")
    public SesionTutoriaResponse buscar(@PathVariable Long id) {
        return sesionTutoriaService.buscar(id);
    }

    @Operation(summary = "Reservar sesión", description = "El estudiante, su padre, el tutor o un ADMIN.")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or @access.canCreateSession(#request, authentication)")
    public ResponseEntity<SesionTutoriaResponse> registrar(@Valid @RequestBody SesionTutoriaRequest request) {
        SesionTutoriaResponse creado = sesionTutoriaService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @Operation(summary = "Actualizar sesión", description = "Participantes de la sesión o ADMIN.")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @access.canAccessSesion(#id, authentication)")
    public SesionTutoriaResponse actualizar(@PathVariable Long id,
                                            @Valid @RequestBody SesionTutoriaRequest request) {
        return sesionTutoriaService.actualizar(id, request);
    }

    @Operation(summary = "Cambiar estado de la sesión", description = "Participantes o ADMIN.")
    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN') or @access.canAccessSesion(#id, authentication)")
    public SesionTutoriaResponse cambiarEstado(@PathVariable Long id,
                                               @Valid @RequestBody EstadoSesionRequest request) {
        return sesionTutoriaService.cambiarEstado(id, request.getEstadoSesion());
    }

    @Operation(summary = "Eliminar sesión", description = "Participantes o ADMIN.")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @access.canAccessSesion(#id, authentication)")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        sesionTutoriaService.eliminar(id);
    }
}
