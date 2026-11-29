package com.example.demo.service.Impl;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.MeResponse;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.entity.CuentaEntity;
import com.example.demo.entity.EstudianteEntity;
import com.example.demo.entity.PadreEntity;
import com.example.demo.entity.RolEntity;
import com.example.demo.entity.TutorEntity;
import com.example.demo.entity.UsuarioEntity;
import com.example.demo.repository.CuentaRepository;
import com.example.demo.repository.EstudianteRepository;
import com.example.demo.repository.PadreRepository;
import com.example.demo.repository.RolRepository;
import com.example.demo.repository.TutorRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.security.JwtUtil;
import com.example.demo.service.AuditoriaService;
import com.example.demo.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {

    private final UsuarioRepository usuarioRepository;
    private final CuentaRepository cuentaRepository;
    private final RolRepository rolRepository;
    private final TutorRepository tutorRepository;
    private final PadreRepository padreRepository;
    private final EstudianteRepository estudianteRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuditoriaService auditoriaService;

    public AuthServiceImpl(UsuarioRepository usuarioRepository,
                           CuentaRepository cuentaRepository,
                           RolRepository rolRepository,
                           TutorRepository tutorRepository,
                           PadreRepository padreRepository,
                           EstudianteRepository estudianteRepository,
                           PasswordEncoder passwordEncoder,
                           JwtUtil jwtUtil,
                           AuditoriaService auditoriaService) {
        this.usuarioRepository = usuarioRepository;
        this.cuentaRepository = cuentaRepository;
        this.rolRepository = rolRepository;
        this.tutorRepository = tutorRepository;
        this.padreRepository = padreRepository;
        this.estudianteRepository = estudianteRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.auditoriaService = auditoriaService;
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        UsuarioEntity usuario = buscarUsuario(request.getNombreUsuario().trim());
        if (usuario == null || !passwordEncoder.matches(request.getContrasenia(), usuario.getContrasenia())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas");
        }
        return construirLogin(usuario);
    }

    @Override
    @Transactional
    public LoginResponse register(RegisterRequest request) {
        String username = request.getNombreUsuario().trim();
        String correo = request.getCorreoElectronico().trim();
        if (usuarioRepository.existsByNombreUsuarioIgnoreCaseAndEstado(username, 1)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El nombre de usuario ya está registrado");
        }
        if (usuarioRepository.existsByCorreoElectronicoIgnoreCaseAndEstado(correo, 1)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo electrónico ya está registrado");
        }

        String rolNombre = request.getRol().trim().toUpperCase();
        if ("ADMIN".equals(rolNombre)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El rol ADMIN no se puede registrar públicamente");
        }
        RolEntity rol = rolRepository.findByNombreRolAndEstado(rolNombre, 1);
        if (rol == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rol no válido. Use ESTUDIANTE, TUTOR o PADRE");
        }

        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setRol(rol);
        usuario.setNombreUsuario(username);
        usuario.setContrasenia(passwordEncoder.encode(request.getContrasenia()));
        usuario.setNombre(request.getNombre().trim());
        usuario.setApellido(request.getApellido().trim());
        usuario.setCorreoElectronico(correo);
        usuario.setEstado(1);
        usuario = usuarioRepository.save(usuario);

        CuentaEntity cuenta = new CuentaEntity();
        cuenta.setUsuario(usuario);
        String nombreCuenta = "Cuenta de " + usuario.getNombre() + " " + usuario.getApellido();
        cuenta.setNombreCuenta(nombreCuenta.length() > 100 ? nombreCuenta.substring(0, 100) : nombreCuenta);
        cuenta.setFechaRegistroCuenta(LocalDateTime.now());
        cuenta.setEstado(1);
        cuentaRepository.save(cuenta);

        crearPerfil(usuario, rolNombre, request);
        auditoriaService.registrarEvento("POST", "Usuario", usuario.getIdUsuario());
        return construirLogin(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public MeResponse me(String username) {
        UsuarioEntity usuario = usuarioRepository.findByNombreUsuarioAndEstado(username, 1);
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no autenticado o inactivo");
        }
        TutorEntity tutor = tutorRepository.findByUsuarioIdUsuarioAndEstado(usuario.getIdUsuario(), 1);
        PadreEntity padre = padreRepository.findByUsuarioIdUsuarioAndEstado(usuario.getIdUsuario(), 1);
        EstudianteEntity estudiante = estudianteRepository.findByUsuarioIdUsuarioAndEstado(usuario.getIdUsuario(), 1);
        return new MeResponse(
                usuario.getIdUsuario(),
                usuario.getNombreUsuario(),
                usuario.getNombre() + " " + usuario.getApellido(),
                usuario.getCorreoElectronico(),
                usuario.getRol().getIdRol(),
                usuario.getRol().getNombreRol(),
                estudiante != null ? estudiante.getIdEstudiante() : null,
                tutor != null ? tutor.getIdTutor() : null,
                padre != null ? padre.getIdPadre() : null,
                usuario.getEstado()
        );
    }

    private void crearPerfil(UsuarioEntity usuario, String rolNombre, RegisterRequest request) {
        switch (rolNombre) {
            case "ESTUDIANTE" -> crearEstudiante(usuario, request);
            case "TUTOR" -> crearTutor(usuario, request);
            case "PADRE" -> crearPadre(usuario, request);
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rol no soportado");
        }
    }

    private void crearEstudiante(UsuarioEntity usuario, RegisterRequest request) {
        if (request.getNivelEscolar() == null || request.getEdad() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Para registrarse como estudiante debe indicar nivelEscolar y edad");
        }
        PadreEntity padre = null;
        if (request.getIdPadre() != null) {
            padre = padreRepository.findByIdPadreAndEstado(request.getIdPadre(), 1);
            if (padre == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Padre no encontrado o inactivo");
            }
        }
        EstudianteEntity estudiante = new EstudianteEntity();
        estudiante.setUsuario(usuario);
        estudiante.setPadre(padre);
        estudiante.setNivelEscolar(request.getNivelEscolar());
        estudiante.setEscuela(request.getEscuela());
        estudiante.setEdad(request.getEdad());
        estudiante.setEstado(1);
        estudianteRepository.save(estudiante);
    }

    private void crearTutor(UsuarioEntity usuario, RegisterRequest request) {
        TutorEntity tutor = new TutorEntity();
        tutor.setUsuario(usuario);
        tutor.setBiografia(request.getBiografia());
        tutor.setAniosExperiencia(request.getAniosExperiencia() != null ? request.getAniosExperiencia() : 0);
        tutor.setCalificacion(request.getCalificacion());
        tutor.setEstado(1);
        tutorRepository.save(tutor);
    }

    private void crearPadre(UsuarioEntity usuario, RegisterRequest request) {
        PadreEntity padre = new PadreEntity();
        padre.setUsuario(usuario);
        padre.setDireccion(request.getDireccion());
        padre.setContactoEmergencia(request.getContactoEmergencia());
        padre.setRelacionConEstudiante(request.getRelacionConEstudiante());
        padre.setEstado(1);
        padreRepository.save(padre);
    }

    private UsuarioEntity buscarUsuario(String identificador) {
        UsuarioEntity usuario = usuarioRepository.findByNombreUsuarioIgnoreCaseAndEstado(identificador, 1);
        if (usuario == null) {
            usuario = usuarioRepository.findByCorreoElectronicoIgnoreCaseAndEstado(identificador, 1);
        }
        return usuario;
    }

    private LoginResponse construirLogin(UsuarioEntity usuario) {
        TutorEntity tutor = tutorRepository.findByUsuarioIdUsuarioAndEstado(usuario.getIdUsuario(), 1);
        PadreEntity padre = padreRepository.findByUsuarioIdUsuarioAndEstado(usuario.getIdUsuario(), 1);
        EstudianteEntity estudiante = estudianteRepository.findByUsuarioIdUsuarioAndEstado(usuario.getIdUsuario(), 1);
        String token = jwtUtil.generarToken(usuario.getNombreUsuario(), usuario.getRol().getNombreRol());
        return new LoginResponse(
                token,
                "Bearer",
                usuario.getIdUsuario(),
                usuario.getNombreUsuario(),
                usuario.getNombre() + " " + usuario.getApellido(),
                usuario.getCorreoElectronico(),
                usuario.getRol().getIdRol(),
                usuario.getRol().getNombreRol(),
                estudiante != null ? estudiante.getIdEstudiante() : null,
                tutor != null ? tutor.getIdTutor() : null,
                padre != null ? padre.getIdPadre() : null
        );
    }
}
