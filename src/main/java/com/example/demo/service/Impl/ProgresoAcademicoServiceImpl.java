package com.example.demo.service.Impl;

import com.example.demo.dto.ProgresoAcademicoRequest;
import com.example.demo.dto.ProgresoAcademicoResponse;
import com.example.demo.entity.AsignaturaEntity;
import com.example.demo.entity.EstudianteEntity;
import com.example.demo.entity.ProgresoAcademicoEntity;
import com.example.demo.entity.UsuarioEntity;
import com.example.demo.repository.AsignaturaRepository;
import com.example.demo.repository.EstudianteRepository;
import com.example.demo.repository.ProgresoAcademicoRepository;
import com.example.demo.service.AuditoriaService;
import com.example.demo.service.ProgresoAcademicoService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProgresoAcademicoServiceImpl implements ProgresoAcademicoService {

    private final ProgresoAcademicoRepository progresoAcademicoRepository;
    private final EstudianteRepository estudianteRepository;
    private final AsignaturaRepository asignaturaRepository;
    private final AuditoriaService auditoriaService;

    public ProgresoAcademicoServiceImpl(ProgresoAcademicoRepository progresoAcademicoRepository,
                                        EstudianteRepository estudianteRepository,
                                        AsignaturaRepository asignaturaRepository,
                                        AuditoriaService auditoriaService) {
        this.progresoAcademicoRepository = progresoAcademicoRepository;
        this.estudianteRepository = estudianteRepository;
        this.asignaturaRepository = asignaturaRepository;
        this.auditoriaService = auditoriaService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProgresoAcademicoResponse> listar() {
        return progresoAcademicoRepository.findByEstadoOrderByIdProgresoAsc(1)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProgresoAcademicoResponse> listarPorEstudiante(Long idEstudiante) {
        return progresoAcademicoRepository.findByEstudianteIdEstudianteAndEstadoOrderByIdProgresoAsc(idEstudiante, 1)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProgresoAcademicoResponse buscar(Long id) {
        return convertir(obtenerProgreso(id));
    }

    @Override
    @Transactional
    public ProgresoAcademicoResponse registrar(ProgresoAcademicoRequest request) {
        if (progresoAcademicoRepository.existsByEstudianteIdEstudianteAndAsignaturaIdAsignaturaAndEstado(
                request.getIdEstudiante(), request.getIdAsignatura(), 1)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un progreso activo para ese estudiante y asignatura");
        }
        ProgresoAcademicoEntity progreso = new ProgresoAcademicoEntity();
        asignarDatos(progreso, request);
        progreso.setEstado(1);
        ProgresoAcademicoEntity guardado = progresoAcademicoRepository.save(progreso);
        auditoriaService.registrarEvento("POST", "ProgresoAcademico", guardado.getIdProgreso());
        return convertir(guardado);
    }

    @Override
    @Transactional
    public ProgresoAcademicoResponse actualizar(Long id, ProgresoAcademicoRequest request) {
        ProgresoAcademicoEntity progreso = obtenerProgreso(id);
        if (progresoAcademicoRepository.existsByEstudianteIdEstudianteAndAsignaturaIdAsignaturaAndIdProgresoNotAndEstado(
                request.getIdEstudiante(), request.getIdAsignatura(), id, 1)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe otro progreso activo para ese estudiante y asignatura");
        }
        asignarDatos(progreso, request);
        ProgresoAcademicoEntity guardado = progresoAcademicoRepository.save(progreso);
        auditoriaService.registrarEvento("PUT", "ProgresoAcademico", id);
        return convertir(guardado);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        ProgresoAcademicoEntity progreso = obtenerProgreso(id);
        progreso.setEstado(0);
        progresoAcademicoRepository.save(progreso);
        auditoriaService.registrarEvento("DELETE", "ProgresoAcademico", id);
    }

    private ProgresoAcademicoEntity obtenerProgreso(Long id) {
        ProgresoAcademicoEntity progresoAcademico = progresoAcademicoRepository.findByIdProgresoAndEstado(id, 1);
        if (progresoAcademico == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Progreso académico no encontrado");
        }
        return progresoAcademico;
    }

    private EstudianteEntity obtenerEstudiante(Long id) {
        EstudianteEntity estudiante = estudianteRepository.findByIdEstudianteAndEstado(id, 1);
        if (estudiante == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estudiante no encontrado o inactivo");
        }
        return estudiante;
    }

    private AsignaturaEntity obtenerMateria(Long id) {
        AsignaturaEntity asignatura = asignaturaRepository.findByIdAsignaturaAndEstado(id, 1);
        if (asignatura == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Materia no encontrada o inactiva");
        }
        return asignatura;
    }

    private void asignarDatos(ProgresoAcademicoEntity progreso, ProgresoAcademicoRequest request) {
        progreso.setEstudiante(obtenerEstudiante(request.getIdEstudiante()));
        progreso.setAsignatura(obtenerMateria(request.getIdAsignatura()));
        progreso.setCalificacion(request.getCalificacion());
        progreso.setNotasProgreso(request.getNotasProgreso());
    }

    private ProgresoAcademicoResponse convertir(ProgresoAcademicoEntity progreso) {
        UsuarioEntity usuarioEstudiante = progreso.getEstudiante().getUsuario();
        return new ProgresoAcademicoResponse(
                progreso.getIdProgreso(),
                progreso.getEstudiante().getIdEstudiante(),
                usuarioEstudiante.getNombre() + " " + usuarioEstudiante.getApellido(),
                progreso.getAsignatura().getIdAsignatura(),
                progreso.getAsignatura().getNombre(),
                progreso.getCalificacion(),
                progreso.getNotasProgreso(),
                progreso.getEstado()
        );
    }
}
