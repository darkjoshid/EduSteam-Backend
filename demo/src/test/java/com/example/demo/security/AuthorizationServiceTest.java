package com.example.demo.security;

import com.example.demo.dto.SesionTutoriaRequest;
import com.example.demo.entity.AsignaturaEntity;
import com.example.demo.entity.EstudianteEntity;
import com.example.demo.entity.PadreEntity;
import com.example.demo.entity.ProgresoAcademicoEntity;
import com.example.demo.entity.RolEntity;
import com.example.demo.entity.SesionTutoriaEntity;
import com.example.demo.entity.TutorEntity;
import com.example.demo.entity.UsuarioEntity;
import com.example.demo.repository.AsignaturaRepository;
import com.example.demo.repository.EstudianteRepository;
import com.example.demo.repository.PadreRepository;
import com.example.demo.repository.ProgresoAcademicoRepository;
import com.example.demo.repository.SesionTutoriaRepository;
import com.example.demo.repository.TutorRepository;
import com.example.demo.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthorizationServiceTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private TutorRepository tutorRepository;
    @Mock private PadreRepository padreRepository;
    @Mock private EstudianteRepository estudianteRepository;
    @Mock private SesionTutoriaRepository sesionTutoriaRepository;
    @Mock private AsignaturaRepository asignaturaRepository;
    @Mock private ProgresoAcademicoRepository progresoAcademicoRepository;

    private AuthorizationService access;

    @BeforeEach
    void setUp() {
        access = new AuthorizationService(usuarioRepository, tutorRepository, padreRepository,
                estudianteRepository, sesionTutoriaRepository, asignaturaRepository,
                progresoAcademicoRepository);
    }

    @Test
    void adminPuedeAccederATodo() {
        Authentication admin = auth("admin", "ADMIN");
        assertTrue(access.isAdmin(admin));
        assertTrue(access.canAccessEstudiante(99L, admin));
        assertTrue(access.canAccessTutor(99L, admin));
        assertTrue(access.canAccessPadre(99L, admin));
        assertTrue(access.canAccessSesion(99L, admin));
        assertTrue(access.canManageProgress(99L, admin));
    }

    @Test
    void estudianteSoloAccedeASuPropioPerfil() {
        Authentication student = auth("estudiante1", "ESTUDIANTE");
        when(estudianteRepository.findByIdEstudianteAndEstado(1L, 1))
                .thenReturn(estudiante(1L, "estudiante1", null));

        assertTrue(access.isEstudianteSelf(1L, student));
        assertTrue(access.canAccessEstudiante(1L, student));
    }

    @Test
    void padreAccedeAlPerfilDeSuHijo() {
        Authentication parent = auth("padre1", "PADRE");
        when(estudianteRepository.findByIdEstudianteAndEstado(1L, 1))
                .thenReturn(estudiante(1L, "estudiante1", "padre1"));

        assertTrue(access.isParentOf(1L, parent));
        assertTrue(access.canAccessEstudiante(1L, parent));
    }

    @Test
    void estudianteNoAccedeAOtroEstudiante() {
        Authentication student = auth("estudiante1", "ESTUDIANTE");
        when(estudianteRepository.findByIdEstudianteAndEstado(2L, 1))
                .thenReturn(estudiante(2L, "estudiante2", "padre2"));
        when(sesionTutoriaRepository.countSesionesTutorEstudiante("estudiante1", 2L)).thenReturn(0L);

        assertFalse(access.canAccessEstudiante(2L, student));
    }

    @Test
    void tutorSoloAdministraSuAsignatura() {
        Authentication tutor = auth("tutor1", "TUTOR");
        when(asignaturaRepository.findByIdAsignaturaAndEstado(5L, 1))
                .thenReturn(asignatura(5L, "tutor1"));

        assertTrue(access.isTutorOfSubject(5L, tutor));
        assertTrue(access.canManageProgress(5L, tutor));
    }

    @Test
    void estudiantePuedeCrearSuPropiaSesion() {
        Authentication student = auth("estudiante1", "ESTUDIANTE");
        when(estudianteRepository.findByIdEstudianteAndEstado(1L, 1))
                .thenReturn(estudiante(1L, "estudiante1", null));

        SesionTutoriaRequest request = new SesionTutoriaRequest();
        request.setIdTutor(1L);
        request.setIdEstudiante(1L);
        assertTrue(access.canCreateSession(request, student));
    }

    @Test
    void participantePuedeAccederALaSesion() {
        Authentication student = auth("estudiante1", "ESTUDIANTE");
        SesionTutoriaEntity sesion = new SesionTutoriaEntity();
        sesion.setTutor(tutor(1L, "tutor1"));
        sesion.setEstudiante(estudiante(1L, "estudiante1", "padre1"));
        when(sesionTutoriaRepository.findByIdSesionAndEstado(7L, 1)).thenReturn(sesion);

        assertTrue(access.canAccessSesion(7L, student));
    }

    @Test
    void estudianteAccedeASuProgreso() {
        Authentication student = auth("estudiante1", "ESTUDIANTE");
        ProgresoAcademicoEntity progreso = new ProgresoAcademicoEntity();
        progreso.setEstudiante(estudiante(1L, "estudiante1", null));
        progreso.setAsignatura(asignatura(1L, "tutor1"));
        when(progresoAcademicoRepository.findByIdProgresoAndEstado(3L, 1)).thenReturn(progreso);
        when(estudianteRepository.findByIdEstudianteAndEstado(1L, 1))
                .thenReturn(estudiante(1L, "estudiante1", null));

        assertTrue(access.canAccessProgreso(3L, student));
    }

    private Authentication auth(String username, String rol) {
        return new UsernamePasswordAuthenticationToken(username, null,
                List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
    }

    private UsuarioEntity usuario(String username) {
        UsuarioEntity u = new UsuarioEntity();
        u.setNombreUsuario(username);
        return u;
    }

    private EstudianteEntity estudiante(Long id, String username, String parentUsername) {
        EstudianteEntity e = new EstudianteEntity();
        e.setIdEstudiante(id);
        e.setUsuario(usuario(username));
        if (parentUsername != null) {
            PadreEntity p = new PadreEntity();
            p.setUsuario(usuario(parentUsername));
            e.setPadre(p);
        }
        return e;
    }

    private TutorEntity tutor(Long id, String username) {
        TutorEntity t = new TutorEntity();
        t.setIdTutor(id);
        t.setUsuario(usuario(username));
        return t;
    }

    private AsignaturaEntity asignatura(Long id, String tutorUsername) {
        AsignaturaEntity a = new AsignaturaEntity();
        a.setIdAsignatura(id);
        a.setTutor(tutor(1L, tutorUsername));
        return a;
    }
}
