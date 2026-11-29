package com.example.demo.service;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.entity.EstudianteEntity;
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
import com.example.demo.service.Impl.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private CuentaRepository cuentaRepository;
    @Mock private RolRepository rolRepository;
    @Mock private TutorRepository tutorRepository;
    @Mock private PadreRepository padreRepository;
    @Mock private EstudianteRepository estudianteRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtUtil jwtUtil;
    @Mock private AuditoriaService auditoriaService;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void loginPorNombreDeUsuarioDevuelveTokenYRol() {
        UsuarioEntity usuario = usuario(1L, "admin", "ADMIN", "hash");
        when(usuarioRepository.findByNombreUsuarioIgnoreCaseAndEstado("admin", 1)).thenReturn(usuario);
        when(passwordEncoder.matches("secreto", "hash")).thenReturn(true);
        when(jwtUtil.generarToken("admin", "ADMIN")).thenReturn("token");

        LoginResponse response = authService.login(login("admin", "secreto"));

        assertEquals("token", response.getToken());
        assertEquals("ADMIN", response.getNombreRol());
        assertEquals(1L, response.getIdUsuario());
        assertNull(response.getIdEstudiante());
    }

    @Test
    void loginPorCorreoElectronicoFunciona() {
        UsuarioEntity usuario = usuario(2L, "tutor1", "TUTOR", "hash");
        when(usuarioRepository.findByNombreUsuarioIgnoreCaseAndEstado("tutor@edustream.test", 1)).thenReturn(null);
        when(usuarioRepository.findByCorreoElectronicoIgnoreCaseAndEstado("tutor@edustream.test", 1)).thenReturn(usuario);
        when(passwordEncoder.matches("secreto", "hash")).thenReturn(true);
        when(jwtUtil.generarToken("tutor1", "TUTOR")).thenReturn("token");

        LoginResponse response = authService.login(login("tutor@edustream.test", "secreto"));

        assertEquals("TUTOR", response.getNombreRol());
        assertEquals(2L, response.getIdUsuario());
    }

    @Test
    void loginConContraseniaIncorrectaDevuelve401() {
        UsuarioEntity usuario = usuario(1L, "admin", "ADMIN", "hash");
        when(usuarioRepository.findByNombreUsuarioIgnoreCaseAndEstado("admin", 1)).thenReturn(usuario);
        when(passwordEncoder.matches("mala", "hash")).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.login(login("admin", "mala")));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    void registroDeEstudianteSinPadreCreaPerfilYDevuelveId() {
        RegisterRequest request = registro("nuevo", "ESTUDIANTE");
        request.setNivelEscolar(5);
        request.setEdad(15);

        when(usuarioRepository.existsByNombreUsuarioIgnoreCaseAndEstado("nuevo", 1)).thenReturn(false);
        when(usuarioRepository.existsByCorreoElectronicoIgnoreCaseAndEstado("nuevo@test.test", 1)).thenReturn(false);
        when(rolRepository.findByNombreRolAndEstado("ESTUDIANTE", 1)).thenReturn(rol("ESTUDIANTE"));
        when(passwordEncoder.encode("Test1234!")).thenReturn("hash");
        when(usuarioRepository.save(any(UsuarioEntity.class))).thenAnswer(inv -> {
            UsuarioEntity u = inv.getArgument(0);
            u.setIdUsuario(10L);
            return u;
        });
        AtomicReference<EstudianteEntity> guardado = new AtomicReference<>();
        when(estudianteRepository.save(any(EstudianteEntity.class))).thenAnswer(inv -> {
            EstudianteEntity e = inv.getArgument(0);
            e.setIdEstudiante(20L);
            guardado.set(e);
            return e;
        });
        when(estudianteRepository.findByUsuarioIdUsuarioAndEstado(10L, 1))
                .thenAnswer(inv -> guardado.get());
        when(jwtUtil.generarToken("nuevo", "ESTUDIANTE")).thenReturn("token");

        LoginResponse response = authService.register(request);

        assertEquals("token", response.getToken());
        assertEquals(20L, response.getIdEstudiante());
        assertNull(response.getIdPadre());
        verify(estudianteRepository).save(any(EstudianteEntity.class));
        verify(cuentaRepository).save(any(com.example.demo.entity.CuentaEntity.class));
        verify(auditoriaService).registrarEvento("POST", "Usuario", 10L);
    }

    @Test
    void registroConUsernameDuplicadoDevuelve409() {
        RegisterRequest request = registro("admin", "ESTUDIANTE");
        when(usuarioRepository.existsByNombreUsuarioIgnoreCaseAndEstado("admin", 1)).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.register(request));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void registroDeAdminEstaProhibido() {
        RegisterRequest request = registro("nuevo", "ADMIN");
        when(usuarioRepository.existsByNombreUsuarioIgnoreCaseAndEstado("nuevo", 1)).thenReturn(false);
        when(usuarioRepository.existsByCorreoElectronicoIgnoreCaseAndEstado("nuevo@test.test", 1)).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.register(request));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void registroDeEstudianteSinNivelNiEdadDevuelve400() {
        RegisterRequest request = registro("nuevo", "ESTUDIANTE");
        when(usuarioRepository.existsByNombreUsuarioIgnoreCaseAndEstado("nuevo", 1)).thenReturn(false);
        when(usuarioRepository.existsByCorreoElectronicoIgnoreCaseAndEstado("nuevo@test.test", 1)).thenReturn(false);
        when(rolRepository.findByNombreRolAndEstado("ESTUDIANTE", 1)).thenReturn(rol("ESTUDIANTE"));
        when(passwordEncoder.encode("Test1234!")).thenReturn("hash");
        when(usuarioRepository.save(any(UsuarioEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authService.register(request));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void registroDeTutorCreaPerfilDeTutor() {
        RegisterRequest request = registro("nuevo_tutor", "TUTOR");
        when(usuarioRepository.existsByNombreUsuarioIgnoreCaseAndEstado("nuevo_tutor", 1)).thenReturn(false);
        when(usuarioRepository.existsByCorreoElectronicoIgnoreCaseAndEstado("nuevo@test.test", 1)).thenReturn(false);
        when(rolRepository.findByNombreRolAndEstado("TUTOR", 1)).thenReturn(rol("TUTOR"));
        when(passwordEncoder.encode("Test1234!")).thenReturn("hash");
        when(usuarioRepository.save(any(UsuarioEntity.class))).thenAnswer(inv -> {
            UsuarioEntity u = inv.getArgument(0);
            u.setIdUsuario(11L);
            return u;
        });
        AtomicReference<TutorEntity> guardado = new AtomicReference<>();
        when(tutorRepository.save(any(TutorEntity.class))).thenAnswer(inv -> {
            TutorEntity t = inv.getArgument(0);
            t.setIdTutor(21L);
            guardado.set(t);
            return t;
        });
        when(tutorRepository.findByUsuarioIdUsuarioAndEstado(11L, 1)).thenAnswer(inv -> guardado.get());
        when(jwtUtil.generarToken("nuevo_tutor", "TUTOR")).thenReturn("token");

        LoginResponse response = authService.register(request);

        assertEquals(21L, response.getIdTutor());
        verify(tutorRepository).save(any(TutorEntity.class));
    }

    private LoginRequest login(String identificador, String contrasenia) {
        LoginRequest request = new LoginRequest();
        request.setNombreUsuario(identificador);
        request.setContrasenia(contrasenia);
        return request;
    }

    private RegisterRequest registro(String username, String rol) {
        RegisterRequest request = new RegisterRequest();
        request.setNombreUsuario(username);
        request.setContrasenia("Test1234!");
        request.setNombre("Nuevo");
        request.setApellido("Usuario");
        request.setCorreoElectronico("nuevo@test.test");
        request.setRol(rol);
        return request;
    }

    private UsuarioEntity usuario(Long id, String username, String rol, String hash) {
        RolEntity r = rol(rol);
        UsuarioEntity u = new UsuarioEntity();
        u.setIdUsuario(id);
        u.setNombreUsuario(username);
        u.setNombre("Nombre");
        u.setApellido("Apellido");
        u.setCorreoElectronico(username + "@test.test");
        u.setContrasenia(hash);
        u.setRol(r);
        u.setEstado(1);
        return u;
    }

    private RolEntity rol(String nombre) {
        RolEntity r = new RolEntity();
        r.setIdRol(1L);
        r.setNombreRol(nombre);
        return r;
    }
}
