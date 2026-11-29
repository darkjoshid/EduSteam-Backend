package com.example.demo.service;

import com.example.demo.dto.SesionTutoriaRequest;
import com.example.demo.dto.SesionTutoriaResponse;
import com.example.demo.entity.AsignaturaEntity;
import com.example.demo.entity.EstadoSesion;
import com.example.demo.entity.EstudianteEntity;
import com.example.demo.entity.RolEntity;
import com.example.demo.entity.SesionTutoriaEntity;
import com.example.demo.entity.TutorEntity;
import com.example.demo.entity.UsuarioEntity;
import com.example.demo.repository.AsignaturaRepository;
import com.example.demo.repository.EstudianteRepository;
import com.example.demo.repository.PadreRepository;
import com.example.demo.repository.SesionTutoriaRepository;
import com.example.demo.repository.TutorRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.Impl.SesionTutoriaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SesionTutoriaServiceImplTest {

    @Mock private SesionTutoriaRepository sesionRepository;
    @Mock private TutorRepository tutorRepository;
    @Mock private EstudianteRepository estudianteRepository;
    @Mock private AsignaturaRepository asignaturaRepository;
    @Mock private PadreRepository padreRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private AuditoriaService auditoriaService;

    private SesionTutoriaServiceImpl service;
    private TutorEntity tutor;
    private EstudianteEntity estudiante;
    private AsignaturaEntity asignatura;

    @BeforeEach
    void setUp() {
        service = new SesionTutoriaServiceImpl(sesionRepository, tutorRepository, estudianteRepository,
                asignaturaRepository, padreRepository, usuarioRepository, auditoriaService);
        tutor = tutor(1L, "tutor1");
        estudiante = estudiante(1L, "estudiante1");
        asignatura = asignatura(2L, tutor);
    }

    @Test
    void registraSesionValidaConEstadoProgramada() {
        stubAsignacion();
        when(sesionRepository.countSolapamientosTutor(eq(1L), any(), any(), any(), isNull(), eq(EstadoSesion.CANCELADA)))
                .thenReturn(0L);
        when(sesionRepository.countSolapamientosEstudiante(eq(1L), any(), any(), any(), isNull(), eq(EstadoSesion.CANCELADA)))
                .thenReturn(0L);
        when(sesionRepository.save(any(SesionTutoriaEntity.class))).thenAnswer(inv -> {
            SesionTutoriaEntity s = inv.getArgument(0);
            s.setIdSesion(10L);
            return s;
        });

        SesionTutoriaResponse response = service.registrar(request(LocalDate.now().plusDays(2),
                LocalTime.of(10, 0), LocalTime.of(11, 0)));

        assertEquals(10L, response.getIdSesion());
        assertEquals(EstadoSesion.PROGRAMADA, response.getEstadoSesion());
        verify(auditoriaService).registrarEvento("POST", "SesionTutoria", 10L);
    }

    @Test
    void rechazaFechaPasada() {
        stubAsignacion();
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.registrar(request(LocalDate.now().minusDays(1),
                        LocalTime.of(10, 0), LocalTime.of(11, 0))));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(sesionRepository, never()).save(any());
    }

    @Test
    void rechazaDuracionMenorAQuinceMinutos() {
        stubAsignacion();
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.registrar(request(LocalDate.now().plusDays(1),
                        LocalTime.of(10, 0), LocalTime.of(10, 5))));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void rechazaSolapamientoDelTutor() {
        stubAsignacion();
        when(sesionRepository.countSolapamientosTutor(eq(1L), any(), any(), any(), isNull(), eq(EstadoSesion.CANCELADA)))
                .thenReturn(1L);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.registrar(request(LocalDate.now().plusDays(1),
                        LocalTime.of(10, 0), LocalTime.of(11, 0))));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void rechazaAsignaturaDeOtroTutor() {
        TutorEntity otro = tutor(2L, "tutor2");
        when(tutorRepository.findByIdTutorAndEstado(1L, 1)).thenReturn(tutor);
        when(asignaturaRepository.findByIdAsignaturaAndEstado(2L, 1)).thenReturn(asignatura(2L, otro));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.registrar(request(LocalDate.now().plusDays(1),
                        LocalTime.of(10, 0), LocalTime.of(11, 0))));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void cancelarPermiteFechaPasadaYSaltaSolapamiento() {
        SesionTutoriaEntity existente = new SesionTutoriaEntity();
        existente.setIdSesion(10L);
        existente.setTutor(tutor);
        existente.setEstudiante(estudiante);
        existente.setAsignatura(asignatura);
        existente.setEstado(1);
        existente.setEstadoSesion(EstadoSesion.PROGRAMADA);
        when(sesionRepository.findByIdSesionAndEstado(10L, 1)).thenReturn(existente);
        stubAsignacion();
        when(sesionRepository.save(any(SesionTutoriaEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        SesionTutoriaRequest request = request(LocalDate.now().minusDays(2),
                LocalTime.of(10, 0), LocalTime.of(11, 0));
        request.setEstadoSesion(EstadoSesion.CANCELADA);

        SesionTutoriaResponse response = service.actualizar(10L, request);

        assertEquals(EstadoSesion.CANCELADA, response.getEstadoSesion());
        verify(sesionRepository, never()).countSolapamientosTutor(any(), any(), any(), any(), any(), any());
    }

    @Test
    void misSesionesDeEstudianteUsaSuPerfil() {
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setIdUsuario(1L);
        usuario.setNombreUsuario("estudiante1");
        RolEntity rol = new RolEntity();
        rol.setNombreRol("ESTUDIANTE");
        usuario.setRol(rol);
        when(usuarioRepository.findByNombreUsuarioAndEstado("estudiante1", 1)).thenReturn(usuario);
        when(estudianteRepository.findByUsuarioIdUsuarioAndEstado(1L, 1)).thenReturn(estudiante);
        when(sesionRepository.findByEstudianteIdEstudianteAndEstadoOrderByFechaSesionDescHoraInicioAsc(1L, 1))
                .thenReturn(List.of());

        assertNotNull(service.listarMias("estudiante1"));
        verify(sesionRepository).findByEstudianteIdEstudianteAndEstadoOrderByFechaSesionDescHoraInicioAsc(1L, 1);
    }

    private void stubAsignacion() {
        when(tutorRepository.findByIdTutorAndEstado(1L, 1)).thenReturn(tutor);
        when(asignaturaRepository.findByIdAsignaturaAndEstado(2L, 1)).thenReturn(asignatura);
        when(estudianteRepository.findByIdEstudianteAndEstado(1L, 1)).thenReturn(estudiante);
    }

    private SesionTutoriaRequest request(LocalDate fecha, LocalTime inicio, LocalTime fin) {
        SesionTutoriaRequest request = new SesionTutoriaRequest();
        request.setIdTutor(1L);
        request.setIdEstudiante(1L);
        request.setIdAsignatura(2L);
        request.setFechaSesion(fecha);
        request.setHoraInicio(inicio);
        request.setHoraFin(fin);
        request.setObservaciones("Prueba");
        return request;
    }

    private TutorEntity tutor(Long id, String username) {
        UsuarioEntity u = new UsuarioEntity();
        u.setNombreUsuario(username);
        u.setNombre("Tutor");
        u.setApellido("Test");
        TutorEntity t = new TutorEntity();
        t.setIdTutor(id);
        t.setUsuario(u);
        return t;
    }

    private EstudianteEntity estudiante(Long id, String username) {
        UsuarioEntity u = new UsuarioEntity();
        u.setNombreUsuario(username);
        u.setNombre("Estudiante");
        u.setApellido("Test");
        EstudianteEntity e = new EstudianteEntity();
        e.setIdEstudiante(id);
        e.setUsuario(u);
        return e;
    }

    private AsignaturaEntity asignatura(Long id, TutorEntity tutor) {
        AsignaturaEntity a = new AsignaturaEntity();
        a.setIdAsignatura(id);
        a.setNombre("Matemáticas");
        a.setTutor(tutor);
        return a;
    }
}
