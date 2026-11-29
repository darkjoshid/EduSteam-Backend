package com.example.demo.service.Impl;

import com.example.demo.dto.EstudianteRequest;
import com.example.demo.dto.EstudianteResponse;
import com.example.demo.entity.EstudianteEntity;
import com.example.demo.entity.PadreEntity;
import com.example.demo.entity.UsuarioEntity;
import com.example.demo.repository.EstudianteRepository;
import com.example.demo.repository.PadreRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.AuditoriaService;
import com.example.demo.service.EstudianteService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class EstudianteServiceImpl implements EstudianteService {

    private final EstudianteRepository estudianteRepository;
    private final PadreRepository padreRepository;
    private final UsuarioRepository usuarioRepository;
    private final AuditoriaService auditoriaService;

    public EstudianteServiceImpl(EstudianteRepository estudianteRepository,
                                 PadreRepository padreRepository,
                                 UsuarioRepository usuarioRepository,
                                 AuditoriaService auditoriaService) {
        this.estudianteRepository = estudianteRepository;
        this.padreRepository = padreRepository;
        this.usuarioRepository = usuarioRepository;
        this.auditoriaService = auditoriaService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EstudianteResponse> listar() {
        List<EstudianteEntity> lista = estudianteRepository.findByEstadoOrderByIdEstudianteAsc(1);
        List<EstudianteResponse> respuesta = new ArrayList<>();
        for (EstudianteEntity estudiante : lista) {
            respuesta.add(convertir(estudiante));
        }
        return respuesta;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EstudianteResponse> listarPorPadre(Long idPadre) {
        return estudianteRepository.findByPadreIdPadreAndEstadoOrderByIdEstudianteAsc(idPadre, 1)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EstudianteResponse buscar(Long id) {
        return convertir(obtenerEstudiante(id));
    }

    @Override
    @Transactional
    public EstudianteResponse registrar(EstudianteRequest request) {
        if (estudianteRepository.existsByUsuarioIdUsuarioAndEstado(request.getIdUsuario(), 1)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El usuario ya está registrado como estudiante");
        }
        EstudianteEntity estudiante = new EstudianteEntity();
        asignarDatos(estudiante, request);
        estudiante.setEstado(1);
        EstudianteEntity guardado = estudianteRepository.save(estudiante);
        auditoriaService.registrarEvento("POST", "Estudiante", guardado.getIdEstudiante());
        return convertir(guardado);
    }

    @Override
    @Transactional
    public EstudianteResponse actualizar(Long id, EstudianteRequest request) {
        EstudianteEntity estudiante = obtenerEstudiante(id);
        if (estudianteRepository.existsByUsuarioIdUsuarioAndEstadoAndIdEstudianteNot(
                request.getIdUsuario(), 1, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El usuario ya está registrado como estudiante");
        }
        asignarDatos(estudiante, request);
        EstudianteEntity guardado = estudianteRepository.save(estudiante);
        auditoriaService.registrarEvento("PUT", "Estudiante", id);
        return convertir(guardado);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        EstudianteEntity estudiante = obtenerEstudiante(id);
        boolean tieneSesionesActivas = estudiante.getSesiones()
                .stream()
                .anyMatch(sesion -> Integer.valueOf(1).equals(sesion.getEstado()));
        boolean tieneProgresosActivos = estudiante.getProgresos()
                .stream()
                .anyMatch(progreso -> Integer.valueOf(1).equals(progreso.getEstado()));
        if (tieneSesionesActivas || tieneProgresosActivos) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar el estudiante porque tiene sesiones o progresos activos");
        }
        estudiante.setEstado(0);
        estudianteRepository.save(estudiante);
        auditoriaService.registrarEvento("DELETE", "Estudiante", id);
    }

    private EstudianteEntity obtenerEstudiante(Long id) {
        EstudianteEntity estudiante = estudianteRepository.findByIdEstudianteAndEstado(id, 1);
        if (estudiante == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Estudiante no encontrado");
        }
        return estudiante;
    }

    private PadreEntity obtenerPadre(Long id) {
        PadreEntity padre = padreRepository.findByIdPadreAndEstado(id, 1);
        if (padre == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Padre no encontrado o inactivo");
        }
        return padre;
    }

    private UsuarioEntity obtenerUsuario(Long id) {
        UsuarioEntity usuario = usuarioRepository.findByIdUsuarioAndEstado(id, 1);
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuario no encontrado o inactivo");
        }
        if (!"ESTUDIANTE".equals(usuario.getRol().getNombreRol())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El usuario no tiene el rol ESTUDIANTE");
        }
        return usuario;
    }

    private void asignarDatos(EstudianteEntity estudiante, EstudianteRequest request) {
        estudiante.setPadre(request.getIdPadre() != null ? obtenerPadre(request.getIdPadre()) : null);
        estudiante.setUsuario(obtenerUsuario(request.getIdUsuario()));
        estudiante.setNivelEscolar(request.getNivelEscolar());
        estudiante.setEscuela(request.getEscuela());
        estudiante.setEdad(request.getEdad());
    }

    private EstudianteResponse convertir(EstudianteEntity estudiante) {
        UsuarioEntity usuario = estudiante.getUsuario();
        PadreEntity padre = estudiante.getPadre();
        UsuarioEntity usuarioPadre = padre != null ? padre.getUsuario() : null;
        return new EstudianteResponse(
                estudiante.getIdEstudiante(),
                padre != null ? padre.getIdPadre() : null,
                usuarioPadre != null ? usuarioPadre.getNombre() + " " + usuarioPadre.getApellido() : null,
                usuario.getIdUsuario(),
                usuario.getNombre() + " " + usuario.getApellido(),
                estudiante.getNivelEscolar(),
                estudiante.getEscuela(),
                estudiante.getEdad(),
                estudiante.getEstado()
        );
    }
}
