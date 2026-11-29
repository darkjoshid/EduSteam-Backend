package com.example.demo.service.Impl;

import com.example.demo.dto.AsignaturaRequest;
import com.example.demo.dto.AsignaturaResponse;
import com.example.demo.entity.AsignaturaEntity;
import com.example.demo.entity.TutorEntity;
import com.example.demo.entity.UsuarioEntity;
import com.example.demo.repository.AsignaturaRepository;
import com.example.demo.repository.TutorRepository;
import com.example.demo.service.AsignaturaService;
import com.example.demo.service.AuditoriaService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AsignaturaServiceImpl implements AsignaturaService {

    private final AsignaturaRepository asignaturaRepository;
    private final TutorRepository tutorRepository;
    private final AuditoriaService auditoriaService;

    public AsignaturaServiceImpl(AsignaturaRepository asignaturaRepository,
                                 TutorRepository tutorRepository,
                                 AuditoriaService auditoriaService) {
        this.asignaturaRepository = asignaturaRepository;
        this.tutorRepository = tutorRepository;
        this.auditoriaService = auditoriaService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AsignaturaResponse> listar() {
        return asignaturaRepository.findByEstadoOrderByIdAsignaturaAsc(1)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AsignaturaResponse> listarPorTutor(Long idTutor) {
        return asignaturaRepository.findByTutorIdTutorAndEstadoOrderByIdAsignaturaAsc(idTutor, 1)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AsignaturaResponse buscar(Long id) {
        return convertir(obtenerAsignatura(id));
    }

    @Override
    @Transactional
    public AsignaturaResponse registrar(AsignaturaRequest request) {
        validarDuplicado(request, null);
        AsignaturaEntity asignatura = new AsignaturaEntity();
        asignarDatos(asignatura, request);
        asignatura.setEstado(1);
        AsignaturaEntity guardado = asignaturaRepository.save(asignatura);
        auditoriaService.registrarEvento("POST", "Asignatura", guardado.getIdAsignatura());
        return convertir(guardado);
    }

    @Override
    @Transactional
    public AsignaturaResponse actualizar(Long id, AsignaturaRequest request) {
        AsignaturaEntity asignatura = obtenerAsignatura(id);
        validarDuplicado(request, id);
        asignarDatos(asignatura, request);
        AsignaturaEntity guardado = asignaturaRepository.save(asignatura);
        auditoriaService.registrarEvento("PUT", "Asignatura", id);
        return convertir(guardado);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        AsignaturaEntity asignatura = obtenerAsignatura(id);
        boolean tieneSesionesActivas = asignatura.getSesiones()
                .stream()
                .anyMatch(sesion -> Integer.valueOf(1).equals(sesion.getEstado()));
        boolean tieneProgresosActivos = asignatura.getProgresos()
                .stream()
                .anyMatch(progreso -> Integer.valueOf(1).equals(progreso.getEstado()));
        if (tieneSesionesActivas || tieneProgresosActivos) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar la asignatura porque tiene sesiones o progresos activos");
        }
        asignatura.setEstado(0);
        asignaturaRepository.save(asignatura);
        auditoriaService.registrarEvento("DELETE", "Asignatura", id);
    }

    private void validarDuplicado(AsignaturaRequest request, Long idExcluir) {
        String nombre = request.getNombre().trim();
        boolean existe = idExcluir == null
                ? asignaturaRepository.existsByTutorIdTutorAndNombreIgnoreCaseAndNivelAndEstado(
                        request.getIdTutor(), nombre, request.getNivel(), 1)
                : asignaturaRepository.existsByTutorIdTutorAndNombreIgnoreCaseAndNivelAndIdAsignaturaNotAndEstado(
                        request.getIdTutor(), nombre, request.getNivel(), idExcluir, 1);
        if (existe) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe una asignatura con ese nombre y nivel para el tutor");
        }
    }

    private AsignaturaEntity obtenerAsignatura(Long id) {
        AsignaturaEntity asignatura = asignaturaRepository.findByIdAsignaturaAndEstado(id, 1);
        if (asignatura == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Asignatura no encontrada");
        }
        return asignatura;
    }

    private TutorEntity obtenerTutor(Long id) {
        TutorEntity tutor = tutorRepository.findByIdTutorAndEstado(id, 1);
        if (tutor == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tutor no encontrado o inactivo");
        }
        return tutor;
    }

    private void asignarDatos(AsignaturaEntity asignatura, AsignaturaRequest request) {
        asignatura.setTutor(obtenerTutor(request.getIdTutor()));
        asignatura.setNombre(request.getNombre().trim());
        asignatura.setDescripcion(request.getDescripcion());
        asignatura.setNivel(request.getNivel());
    }

    private AsignaturaResponse convertir(AsignaturaEntity asignatura) {
        UsuarioEntity usuarioTutor = asignatura.getTutor().getUsuario();
        return new AsignaturaResponse(
                asignatura.getIdAsignatura(),
                asignatura.getTutor().getIdTutor(),
                usuarioTutor.getNombre() + " " + usuarioTutor.getApellido(),
                asignatura.getNombre(),
                asignatura.getDescripcion(),
                asignatura.getNivel(),
                asignatura.getEstado()
        );
    }
}
