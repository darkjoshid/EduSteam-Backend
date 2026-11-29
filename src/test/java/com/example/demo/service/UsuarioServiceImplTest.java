package com.example.demo.service;

import com.example.demo.dto.UsuarioRequest;
import com.example.demo.entity.RolEntity;
import com.example.demo.entity.UsuarioEntity;
import com.example.demo.repository.EstudianteRepository;
import com.example.demo.repository.PadreRepository;
import com.example.demo.repository.RolRepository;
import com.example.demo.repository.TutorRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.Impl.UsuarioServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private RolRepository rolRepository;
    @Mock private TutorRepository tutorRepository;
    @Mock private PadreRepository padreRepository;
    @Mock private EstudianteRepository estudianteRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuditoriaService auditoriaService;

    @InjectMocks
    private UsuarioServiceImpl service;

    @Test
    void registrarConContraseniaCortaDevuelve400() {
        UsuarioRequest request = request("nuevo", "123");
        when(usuarioRepository.existsByNombreUsuarioIgnoreCaseAndEstado("nuevo", 1)).thenReturn(false);
        when(usuarioRepository.existsByCorreoElectronicoIgnoreCaseAndEstado("nuevo@test.test", 1)).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.registrar(request));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void registrarConCorreoDuplicadoIgnorandoMayusculasDevuelve409() {
        UsuarioRequest request = request("nuevo", "Test1234!");
        when(usuarioRepository.existsByNombreUsuarioIgnoreCaseAndEstado("nuevo", 1)).thenReturn(false);
        when(usuarioRepository.existsByCorreoElectronicoIgnoreCaseAndEstado("nuevo@test.test", 1)).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.registrar(request));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void actualizarConContraseniaVaciaConservaLaAnterior() {
        UsuarioEntity usuario = usuario(1L, "admin", "ADMIN", "hash-viejo");
        when(usuarioRepository.findByIdUsuarioAndEstado(1L, 1)).thenReturn(usuario);
        when(usuarioRepository.existsByNombreUsuarioIgnoreCaseAndIdUsuarioNotAndEstado("admin", 1L, 1)).thenReturn(false);
        when(usuarioRepository.existsByCorreoElectronicoIgnoreCaseAndIdUsuarioNotAndEstado("admin@test.test", 1L, 1)).thenReturn(false);
        when(rolRepository.findByIdRolAndEstado(1L, 1)).thenReturn(rol("ADMIN"));
        when(usuarioRepository.save(any(UsuarioEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        UsuarioRequest request = request("admin", "");
        request.setIdRol(1L);
        service.actualizar(1L, request);

        assertEquals("hash-viejo", usuario.getContrasenia());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void eliminarUsuarioConPerfilActivoDevuelve409() {
        UsuarioEntity usuario = usuario(1L, "tutor1", "TUTOR", "hash");
        when(usuarioRepository.findByIdUsuarioAndEstado(1L, 1)).thenReturn(usuario);
        when(tutorRepository.existsByUsuarioIdUsuarioAndEstado(1L, 1)).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.eliminar(1L));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void cambiarRolConPerfilIncompatibleDevuelve409() {
        UsuarioEntity usuario = usuario(1L, "tutor1", "TUTOR", "hash");
        when(usuarioRepository.findByIdUsuarioAndEstado(1L, 1)).thenReturn(usuario);
        when(usuarioRepository.existsByNombreUsuarioIgnoreCaseAndIdUsuarioNotAndEstado("tutor1", 1L, 1)).thenReturn(false);
        when(usuarioRepository.existsByCorreoElectronicoIgnoreCaseAndIdUsuarioNotAndEstado("tutor1@test.test", 1L, 1)).thenReturn(false);
        when(rolRepository.findByIdRolAndEstado(2L, 1)).thenReturn(rol("ESTUDIANTE"));
        when(tutorRepository.existsByUsuarioIdUsuarioAndEstado(1L, 1)).thenReturn(true);

        UsuarioRequest request = request("tutor1", "Test1234!");
        request.setIdRol(2L);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.actualizar(1L, request));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    private UsuarioRequest request(String username, String password) {
        UsuarioRequest request = new UsuarioRequest();
        request.setIdRol(1L);
        request.setNombreUsuario(username);
        request.setContrasenia(password);
        request.setNombre("Nombre");
        request.setApellido("Apellido");
        request.setCorreoElectronico(username + "@test.test");
        return request;
    }

    private UsuarioEntity usuario(Long id, String username, String rol, String hash) {
        UsuarioEntity u = new UsuarioEntity();
        u.setIdUsuario(id);
        u.setNombreUsuario(username);
        u.setNombre("Nombre");
        u.setApellido("Apellido");
        u.setCorreoElectronico(username + "@test.test");
        u.setContrasenia(hash);
        u.setRol(rol(rol));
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
