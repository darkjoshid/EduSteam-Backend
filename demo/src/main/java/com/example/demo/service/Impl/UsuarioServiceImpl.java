package com.example.demo.service.Impl;

import com.example.demo.dto.UsuarioRequest;
import com.example.demo.dto.UsuarioResponse;
import com.example.demo.entity.RolEntity;
import com.example.demo.entity.UsuarioEntity;
import com.example.demo.repository.EstudianteRepository;
import com.example.demo.repository.PadreRepository;
import com.example.demo.repository.RolRepository;
import com.example.demo.repository.TutorRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.AuditoriaService;
import com.example.demo.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final TutorRepository tutorRepository;
    private final PadreRepository padreRepository;
    private final EstudianteRepository estudianteRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditoriaService auditoriaService;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository,
                              RolRepository rolRepository,
                              TutorRepository tutorRepository,
                              PadreRepository padreRepository,
                              EstudianteRepository estudianteRepository,
                              PasswordEncoder passwordEncoder,
                              AuditoriaService auditoriaService) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.tutorRepository = tutorRepository;
        this.padreRepository = padreRepository;
        this.estudianteRepository = estudianteRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditoriaService = auditoriaService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findByEstadoOrderByIdUsuarioAsc(1)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse buscar(Long id) {
        return convertir(obtenerUsuario(id));
    }

    @Override
    @Transactional
    public UsuarioResponse registrar(UsuarioRequest request) {
        String nombreUsuario = request.getNombreUsuario().trim();
        String correo = request.getCorreoElectronico().trim();
        if (usuarioRepository.existsByNombreUsuarioIgnoreCaseAndEstado(nombreUsuario, 1)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El nombre de usuario ya está registrado");
        }
        if (usuarioRepository.existsByCorreoElectronicoIgnoreCaseAndEstado(correo, 1)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo electrónico ya está registrado");
        }
        validarContrasenia(request.getContrasenia(), true);

        UsuarioEntity usuario = new UsuarioEntity();
        asignarDatos(usuario, request);
        usuario.setContrasenia(passwordEncoder.encode(request.getContrasenia()));
        usuario.setEstado(1);
        UsuarioEntity guardado = usuarioRepository.save(usuario);
        auditoriaService.registrarEvento("POST", "Usuario", guardado.getIdUsuario());
        return convertir(guardado);
    }

    @Override
    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest request) {
        UsuarioEntity usuario = obtenerUsuario(id);
        String nombreUsuario = request.getNombreUsuario().trim();
        String correo = request.getCorreoElectronico().trim();
        if (usuarioRepository.existsByNombreUsuarioIgnoreCaseAndIdUsuarioNotAndEstado(nombreUsuario, id, 1)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El nombre de usuario ya está registrado");
        }
        if (usuarioRepository.existsByCorreoElectronicoIgnoreCaseAndIdUsuarioNotAndEstado(correo, id, 1)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo electrónico ya está registrado");
        }
        validarCambioRol(usuario, request.getIdRol());
        validarContrasenia(request.getContrasenia(), false);

        asignarDatos(usuario, request);
        if (request.getContrasenia() != null && !request.getContrasenia().isBlank()) {
            usuario.setContrasenia(passwordEncoder.encode(request.getContrasenia()));
        }
        UsuarioEntity guardado = usuarioRepository.save(usuario);
        auditoriaService.registrarEvento("PUT", "Usuario", id);
        return convertir(guardado);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        UsuarioEntity usuario = obtenerUsuario(id);
        boolean tieneCuentasActivas = usuario.getCuentas()
                .stream()
                .anyMatch(cuenta -> Integer.valueOf(1).equals(cuenta.getEstado()));
        if (tieneCuentasActivas) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar el usuario porque tiene cuentas activas");
        }
        if (tienePerfilActivo(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar el usuario porque tiene un perfil activo (tutor, padre o estudiante)");
        }
        usuario.setEstado(0);
        usuarioRepository.save(usuario);
        auditoriaService.registrarEvento("DELETE", "Usuario", id);
    }

    private boolean tienePerfilActivo(Long idUsuario) {
        return tutorRepository.existsByUsuarioIdUsuarioAndEstado(idUsuario, 1)
                || padreRepository.existsByUsuarioIdUsuarioAndEstado(idUsuario, 1)
                || estudianteRepository.existsByUsuarioIdUsuarioAndEstado(idUsuario, 1);
    }

    private void validarCambioRol(UsuarioEntity usuario, Long nuevoIdRol) {
        RolEntity nuevoRol = obtenerRol(nuevoIdRol);
        String actual = usuario.getRol().getNombreRol();
        String nuevo = nuevoRol.getNombreRol();
        if (actual.equals(nuevo)) {
            return;
        }
        boolean tieneTutor = tutorRepository.existsByUsuarioIdUsuarioAndEstado(usuario.getIdUsuario(), 1);
        boolean tienePadre = padreRepository.existsByUsuarioIdUsuarioAndEstado(usuario.getIdUsuario(), 1);
        boolean tieneEstudiante = estudianteRepository.existsByUsuarioIdUsuarioAndEstado(usuario.getIdUsuario(), 1);
        if ((tieneTutor && !"TUTOR".equals(nuevo))
                || (tienePadre && !"PADRE".equals(nuevo))
                || (tieneEstudiante && !"ESTUDIANTE".equals(nuevo))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede cambiar el rol mientras el usuario tenga un perfil activo incompatible");
        }
    }

    private void validarContrasenia(String contrasenia, boolean obligatoria) {
        if (contrasenia == null || contrasenia.isBlank()) {
            if (obligatoria) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña es obligatoria");
            }
            return;
        }
        if (contrasenia.length() < 8 || contrasenia.length() > 60) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La contraseña debe tener entre 8 y 60 caracteres");
        }
    }

    private UsuarioEntity obtenerUsuario(Long id) {
        UsuarioEntity usuario = usuarioRepository.findByIdUsuarioAndEstado(id, 1);
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }
        return usuario;
    }

    private RolEntity obtenerRol(Long id) {
        RolEntity rol = rolRepository.findByIdRolAndEstado(id, 1);
        if (rol == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rol no encontrado o inactivo");
        }
        return rol;
    }

    private void asignarDatos(UsuarioEntity usuario, UsuarioRequest request) {
        usuario.setRol(obtenerRol(request.getIdRol()));
        usuario.setNombreUsuario(request.getNombreUsuario().trim());
        usuario.setNombre(request.getNombre().trim());
        usuario.setApellido(request.getApellido().trim());
        usuario.setCorreoElectronico(request.getCorreoElectronico().trim());
    }

    private UsuarioResponse convertir(UsuarioEntity usuario) {
        return new UsuarioResponse(
                usuario.getIdUsuario(),
                usuario.getRol().getIdRol(),
                usuario.getRol().getNombreRol(),
                usuario.getNombreUsuario(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getCorreoElectronico(),
                usuario.getEstado()
        );
    }
}
