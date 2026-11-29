package com.example.demo.service.Impl;

import com.example.demo.dto.AsignaturaResumenResponse;
import com.example.demo.dto.TutorRequest;
import com.example.demo.dto.TutorResponse;
import com.example.demo.entity.AsignaturaEntity;
import com.example.demo.entity.TutorEntity;
import com.example.demo.entity.UsuarioEntity;
import com.example.demo.repository.TutorRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.AuditoriaService;
import com.example.demo.service.TutorService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TutorServiceImpl implements TutorService {

    private final TutorRepository tutorRepository;
    private final UsuarioRepository usuarioRepository;
    private final AuditoriaService auditoriaService;

    public TutorServiceImpl(TutorRepository tutorRepository,
                            UsuarioRepository usuarioRepository,
                            AuditoriaService auditoriaService) {
        this.tutorRepository = tutorRepository;
        this.usuarioRepository = usuarioRepository;
        this.auditoriaService = auditoriaService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TutorResponse> listar() {
        return tutorRepository.findByEstadoOrderByIdTutorAsc(1)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TutorResponse> listarPaginado(Pageable pageable) {
        return tutorRepository.findByEstado(1, pageable).map(this::convertir);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TutorResponse> buscar(String materia, Integer nivel) {
        String filtro = (materia == null || materia.isBlank()) ? null : materia.trim();
        return tutorRepository.buscar(filtro, nivel)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TutorResponse buscar(Long id) {
        return convertir(obtenerTutor(id));
    }

    @Override
    @Transactional
    public TutorResponse registrar(TutorRequest request) {
        if (tutorRepository.existsByUsuarioIdUsuarioAndEstado(request.getIdUsuario(), 1)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El usuario ya está registrado como tutor");
        }
        TutorEntity tutor = new TutorEntity();
        asignarDatos(tutor, request);
        tutor.setEstado(1);
        TutorEntity guardado = tutorRepository.save(tutor);
        auditoriaService.registrarEvento("POST", "Tutor", guardado.getIdTutor());
        return convertir(guardado);
    }

    @Override
    @Transactional
    public TutorResponse actualizar(Long id, TutorRequest request) {
        TutorEntity tutor = obtenerTutor(id);
        if (tutorRepository.existsByUsuarioIdUsuarioAndEstadoAndIdTutorNot(
                request.getIdUsuario(), 1, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El usuario ya está registrado como tutor");
        }
        asignarDatos(tutor, request);
        TutorEntity guardado = tutorRepository.save(tutor);
        auditoriaService.registrarEvento("PUT", "Tutor", id);
        return convertir(guardado);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        TutorEntity tutor = obtenerTutor(id);
        boolean tieneAsignaturasActivas = tutor.getAsignaturas()
                .stream()
                .anyMatch(asignatura -> Integer.valueOf(1).equals(asignatura.getEstado()));
        boolean tieneSesionesActivas = tutor.getSesiones()
                .stream()
                .anyMatch(sesion -> Integer.valueOf(1).equals(sesion.getEstado()));
        if (tieneAsignaturasActivas || tieneSesionesActivas) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar el tutor porque tiene asignaturas o sesiones activas");
        }
        tutor.setEstado(0);
        tutorRepository.save(tutor);
        auditoriaService.registrarEvento("DELETE", "Tutor", id);
    }

    private TutorEntity obtenerTutor(Long id) {
        TutorEntity tutor = tutorRepository.findByIdTutorAndEstado(id, 1);
        if (tutor == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor no encontrado");
        }
        return tutor;
    }

    private UsuarioEntity obtenerUsuario(Long id) {
        UsuarioEntity usuario = usuarioRepository.findByIdUsuarioAndEstado(id, 1);
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuario no encontrado o inactivo");
        }
        if (!"TUTOR".equals(usuario.getRol().getNombreRol())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El usuario no tiene el rol TUTOR");
        }
        return usuario;
    }

    private void asignarDatos(TutorEntity tutor, TutorRequest request) {
        tutor.setUsuario(obtenerUsuario(request.getIdUsuario()));
        tutor.setBiografia(request.getBiografia());
        tutor.setAniosExperiencia(request.getAniosExperiencia());
        tutor.setCalificacion(request.getCalificacion());
    }

    private TutorResponse convertir(TutorEntity tutor) {
        UsuarioEntity usuario = tutor.getUsuario();
        List<AsignaturaResumenResponse> asignaturas = tutor.getAsignaturas().stream()
                .filter(a -> Integer.valueOf(1).equals(a.getEstado()))
                .map(this::resumen)
                .toList();
        return new TutorResponse(
                tutor.getIdTutor(),
                usuario.getIdUsuario(),
                usuario.getNombre() + " " + usuario.getApellido(),
                tutor.getBiografia(),
                tutor.getAniosExperiencia(),
                tutor.getCalificacion(),
                tutor.getEstado(),
                asignaturas
        );
    }

    private AsignaturaResumenResponse resumen(AsignaturaEntity asignatura) {
        return new AsignaturaResumenResponse(
                asignatura.getIdAsignatura(),
                asignatura.getNombre(),
                asignatura.getNivel()
        );
    }
}
