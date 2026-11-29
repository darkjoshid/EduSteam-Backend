package com.example.demo.service.Impl;

import com.example.demo.dto.SesionTutoriaRequest;
import com.example.demo.dto.SesionTutoriaResponse;
import com.example.demo.entity.AsignaturaEntity;
import com.example.demo.entity.EstadoSesion;
import com.example.demo.entity.EstudianteEntity;
import com.example.demo.entity.PadreEntity;
import com.example.demo.entity.SesionTutoriaEntity;
import com.example.demo.entity.TutorEntity;
import com.example.demo.entity.UsuarioEntity;
import com.example.demo.repository.AsignaturaRepository;
import com.example.demo.repository.EstudianteRepository;
import com.example.demo.repository.PadreRepository;
import com.example.demo.repository.SesionTutoriaRepository;
import com.example.demo.repository.TutorRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.AuditoriaService;
import com.example.demo.service.SesionTutoriaService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

@Service
public class SesionTutoriaServiceImpl implements SesionTutoriaService {

    private static final long DURACION_MINIMA_MINUTOS = 15;
    private static final long DURACION_MAXIMA_MINUTOS = 240;

    private final SesionTutoriaRepository sesionTutoriaRepository;
    private final TutorRepository tutorRepository;
    private final EstudianteRepository estudianteRepository;
    private final AsignaturaRepository asignaturaRepository;
    private final PadreRepository padreRepository;
    private final UsuarioRepository usuarioRepository;
    private final AuditoriaService auditoriaService;

    public SesionTutoriaServiceImpl(SesionTutoriaRepository sesionTutoriaRepository,
                                    TutorRepository tutorRepository,
                                    EstudianteRepository estudianteRepository,
                                    AsignaturaRepository asignaturaRepository,
                                    PadreRepository padreRepository,
                                    UsuarioRepository usuarioRepository,
                                    AuditoriaService auditoriaService) {
        this.sesionTutoriaRepository = sesionTutoriaRepository;
        this.tutorRepository = tutorRepository;
        this.estudianteRepository = estudianteRepository;
        this.asignaturaRepository = asignaturaRepository;
        this.padreRepository = padreRepository;
        this.usuarioRepository = usuarioRepository;
        this.auditoriaService = auditoriaService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SesionTutoriaResponse> listar() {
        return sesionTutoriaRepository.findByEstadoOrderByFechaSesionDescHoraInicioAsc(1)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SesionTutoriaResponse> listarPorEstudiante(Long idEstudiante) {
        return sesionTutoriaRepository.findByEstudianteIdEstudianteAndEstadoOrderByFechaSesionDescHoraInicioAsc(idEstudiante, 1)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SesionTutoriaResponse> listarPorTutor(Long idTutor) {
        return sesionTutoriaRepository.findByTutorIdTutorAndEstadoOrderByFechaSesionDescHoraInicioAsc(idTutor, 1)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SesionTutoriaResponse> listarPorPadre(Long idPadre) {
        return sesionTutoriaRepository.findByEstudiantePadreIdPadreAndEstadoOrderByFechaSesionDescHoraInicioAsc(idPadre, 1)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SesionTutoriaResponse> listarMias(String username) {
        UsuarioEntity usuario = usuarioRepository.findByNombreUsuarioAndEstado(username, 1);
        if (usuario == null) {
            return List.of();
        }
        String rol = usuario.getRol().getNombreRol();
        if ("ADMIN".equals(rol)) {
            return listar();
        }
        if ("TUTOR".equals(rol)) {
            TutorEntity tutor = tutorRepository.findByUsuarioIdUsuarioAndEstado(usuario.getIdUsuario(), 1);
            return tutor != null ? listarPorTutor(tutor.getIdTutor()) : List.of();
        }
        if ("ESTUDIANTE".equals(rol)) {
            EstudianteEntity estudiante = estudianteRepository.findByUsuarioIdUsuarioAndEstado(usuario.getIdUsuario(), 1);
            return estudiante != null ? listarPorEstudiante(estudiante.getIdEstudiante()) : List.of();
        }
        if ("PADRE".equals(rol)) {
            PadreEntity padre = padreRepository.findByUsuarioIdUsuarioAndEstado(usuario.getIdUsuario(), 1);
            return padre != null ? listarPorPadre(padre.getIdPadre()) : List.of();
        }
        return List.of();
    }

    @Override
    @Transactional(readOnly = true)
    public SesionTutoriaResponse buscar(Long id) {
        return convertir(obtenerSesion(id));
    }

    @Override
    @Transactional
    public SesionTutoriaResponse registrar(SesionTutoriaRequest request) {
        SesionTutoriaEntity sesion = new SesionTutoriaEntity();
        asignarDatos(sesion, request);
        sesion.setEstado(1);
        sesion.setEstadoSesion(EstadoSesion.PROGRAMADA);
        validarHorario(request, EstadoSesion.PROGRAMADA, null);
        SesionTutoriaEntity guardado = sesionTutoriaRepository.save(sesion);
        auditoriaService.registrarEvento("POST", "SesionTutoria", guardado.getIdSesion());
        return convertir(guardado);
    }

    @Override
    @Transactional
    public SesionTutoriaResponse actualizar(Long id, SesionTutoriaRequest request) {
        SesionTutoriaEntity sesion = obtenerSesion(id);
        EstadoSesion nuevoEstado = request.getEstadoSesion() != null
                ? request.getEstadoSesion()
                : sesion.getEstadoSesion();
        asignarDatos(sesion, request);
        validarHorario(request, nuevoEstado, id);
        sesion.setEstadoSesion(nuevoEstado);
        SesionTutoriaEntity guardado = sesionTutoriaRepository.save(sesion);
        auditoriaService.registrarEvento("PUT", "SesionTutoria", id);
        return convertir(guardado);
    }

    @Override
    @Transactional
    public SesionTutoriaResponse cambiarEstado(Long id, EstadoSesion estadoSesion) {
        SesionTutoriaEntity sesion = obtenerSesion(id);
        sesion.setEstadoSesion(estadoSesion);
        SesionTutoriaEntity guardado = sesionTutoriaRepository.save(sesion);
        auditoriaService.registrarEvento("PATCH", "SesionTutoria", id);
        return convertir(guardado);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        SesionTutoriaEntity sesion = obtenerSesion(id);
        sesion.setEstado(0);
        sesionTutoriaRepository.save(sesion);
        auditoriaService.registrarEvento("DELETE", "SesionTutoria", id);
    }

    private void validarHorario(SesionTutoriaRequest request, EstadoSesion estado, Long idExcluir) {
        if (!request.getHoraFin().isAfter(request.getHoraInicio())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La hora de fin debe ser posterior a la hora de inicio");
        }
        long minutos = Duration.between(request.getHoraInicio(), request.getHoraFin()).toMinutes();
        if (minutos < DURACION_MINIMA_MINUTOS || minutos > DURACION_MAXIMA_MINUTOS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La duración de la sesión debe estar entre 15 minutos y 4 horas");
        }
        boolean permiteFechaPasada = estado == EstadoSesion.COMPLETADA || estado == EstadoSesion.CANCELADA;
        if (!permiteFechaPasada && request.getFechaSesion().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La fecha de la sesión no puede ser anterior a hoy");
        }
        if (estado == EstadoSesion.CANCELADA || estado == EstadoSesion.COMPLETADA) {
            return;
        }
        long tutorOcupado = sesionTutoriaRepository.countSolapamientosTutor(
                request.getIdTutor(), request.getFechaSesion(), request.getHoraInicio(),
                request.getHoraFin(), idExcluir, EstadoSesion.CANCELADA);
        if (tutorOcupado > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El tutor ya tiene una sesión en ese horario");
        }
        long estudianteOcupado = sesionTutoriaRepository.countSolapamientosEstudiante(
                request.getIdEstudiante(), request.getFechaSesion(), request.getHoraInicio(),
                request.getHoraFin(), idExcluir, EstadoSesion.CANCELADA);
        if (estudianteOcupado > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El estudiante ya tiene una sesión en ese horario");
        }
    }

    private SesionTutoriaEntity obtenerSesion(Long id) {
        SesionTutoriaEntity sesionTutoria = sesionTutoriaRepository.findByIdSesionAndEstado(id, 1);
        if (sesionTutoria == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sesión de tutoría no encontrada");
        }
        return sesionTutoria;
    }

    private TutorEntity obtenerTutor(Long id) {
        TutorEntity tutor = tutorRepository.findByIdTutorAndEstado(id, 1);
        if (tutor == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tutor no encontrado o inactivo");
        }
        return tutor;
    }

    private EstudianteEntity obtenerEstudiante(Long id) {
        EstudianteEntity estudiante = estudianteRepository.findByIdEstudianteAndEstado(id, 1);
        if (estudiante == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estudiante no encontrado o inactivo");
        }
        return estudiante;
    }

    private AsignaturaEntity obtenerAsignatura(Long id) {
        AsignaturaEntity asignatura = asignaturaRepository.findByIdAsignaturaAndEstado(id, 1);
        if (asignatura == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Asignatura no encontrada o inactiva");
        }
        return asignatura;
    }

    private void asignarDatos(SesionTutoriaEntity sesion, SesionTutoriaRequest request) {
        TutorEntity tutor = obtenerTutor(request.getIdTutor());
        AsignaturaEntity asignatura = obtenerAsignatura(request.getIdAsignatura());
        if (!asignatura.getTutor().getIdTutor().equals(tutor.getIdTutor())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La asignatura seleccionada no pertenece al tutor");
        }
        sesion.setTutor(tutor);
        sesion.setEstudiante(obtenerEstudiante(request.getIdEstudiante()));
        sesion.setAsignatura(asignatura);
        sesion.setFechaSesion(request.getFechaSesion());
        sesion.setHoraInicio(request.getHoraInicio());
        sesion.setHoraFin(request.getHoraFin());
        sesion.setObservaciones(request.getObservaciones());
    }

    private SesionTutoriaResponse convertir(SesionTutoriaEntity sesion) {
        UsuarioEntity usuarioTutor = sesion.getTutor().getUsuario();
        UsuarioEntity usuarioEstudiante = sesion.getEstudiante().getUsuario();
        return new SesionTutoriaResponse(
                sesion.getIdSesion(),
                sesion.getTutor().getIdTutor(),
                usuarioTutor.getNombre() + " " + usuarioTutor.getApellido(),
                sesion.getEstudiante().getIdEstudiante(),
                usuarioEstudiante.getNombre() + " " + usuarioEstudiante.getApellido(),
                sesion.getAsignatura().getIdAsignatura(),
                sesion.getAsignatura().getNombre(),
                sesion.getFechaSesion(),
                sesion.getHoraInicio(),
                sesion.getHoraFin(),
                sesion.getObservaciones(),
                sesion.getEstado(),
                sesion.getEstadoSesion()
        );
    }
}
