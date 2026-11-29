package com.example.demo.service.Impl;

import com.example.demo.dto.PadreRequest;
import com.example.demo.dto.PadreResponse;
import com.example.demo.entity.PadreEntity;
import com.example.demo.entity.UsuarioEntity;
import com.example.demo.repository.PadreRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.AuditoriaService;
import com.example.demo.service.PadreService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PadreServiceImpl implements PadreService {

    private final PadreRepository padreRepository;
    private final UsuarioRepository usuarioRepository;
    private final AuditoriaService auditoriaService;

    public PadreServiceImpl(PadreRepository padreRepository,
                            UsuarioRepository usuarioRepository,
                            AuditoriaService auditoriaService) {
        this.padreRepository = padreRepository;
        this.usuarioRepository = usuarioRepository;
        this.auditoriaService = auditoriaService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PadreResponse> listar() {
        return padreRepository.findByEstadoOrderByIdPadreAsc(1)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PadreResponse buscar(Long id) {
        return convertir(obtenerPadre(id));
    }

    @Override
    @Transactional
    public PadreResponse registrar(PadreRequest request) {
        if (padreRepository.existsByUsuarioIdUsuarioAndEstado(request.getIdUsuario(), 1)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El usuario ya está registrado como padre");
        }
        PadreEntity padre = new PadreEntity();
        asignarDatos(padre, request);
        padre.setEstado(1);
        PadreEntity guardado = padreRepository.save(padre);
        auditoriaService.registrarEvento("POST", "Padre", guardado.getIdPadre());
        return convertir(guardado);
    }

    @Override
    @Transactional
    public PadreResponse actualizar(Long id, PadreRequest request) {
        PadreEntity padre = obtenerPadre(id);
        if (padreRepository.existsByUsuarioIdUsuarioAndEstadoAndIdPadreNot(
                request.getIdUsuario(), 1, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El usuario ya está registrado como padre");
        }
        asignarDatos(padre, request);
        PadreEntity guardado = padreRepository.save(padre);
        auditoriaService.registrarEvento("PUT", "Padre", id);
        return convertir(guardado);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        PadreEntity padre = obtenerPadre(id);
        boolean tieneEstudiantesActivos = padre.getEstudiantes()
                .stream()
                .anyMatch(estudiante -> Integer.valueOf(1).equals(estudiante.getEstado()));
        if (tieneEstudiantesActivos) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar el padre porque tiene estudiantes activos");
        }
        padre.setEstado(0);
        padreRepository.save(padre);
        auditoriaService.registrarEvento("DELETE", "Padre", id);
    }

    private PadreEntity obtenerPadre(Long id) {
        PadreEntity padre = padreRepository.findByIdPadreAndEstado(id, 1);
        if (padre == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Padre no encontrado");
        }
        return padre;
    }

    private UsuarioEntity obtenerUsuario(Long id) {
        UsuarioEntity usuario = usuarioRepository.findByIdUsuarioAndEstado(id, 1);
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuario no encontrado o inactivo");
        }
        if (!"PADRE".equals(usuario.getRol().getNombreRol())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El usuario no tiene el rol PADRE");
        }
        return usuario;
    }

    private void asignarDatos(PadreEntity padre, PadreRequest request) {
        padre.setUsuario(obtenerUsuario(request.getIdUsuario()));
        padre.setDireccion(request.getDireccion());
        padre.setContactoEmergencia(request.getContactoEmergencia());
        padre.setRelacionConEstudiante(request.getRelacionConEstudiante());
    }

    private PadreResponse convertir(PadreEntity padre) {
        UsuarioEntity usuario = padre.getUsuario();
        return new PadreResponse(
                padre.getIdPadre(),
                usuario.getIdUsuario(),
                usuario.getNombre() + " " + usuario.getApellido(),
                padre.getDireccion(),
                padre.getContactoEmergencia(),
                padre.getRelacionConEstudiante(),
                padre.getEstado()
        );
    }
}
