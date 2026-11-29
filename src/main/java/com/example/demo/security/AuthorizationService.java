package com.example.demo.security;

import com.example.demo.dto.SesionTutoriaRequest;
import com.example.demo.entity.AsignaturaEntity;
import com.example.demo.entity.EstudianteEntity;
import com.example.demo.entity.PadreEntity;
import com.example.demo.entity.ProgresoAcademicoEntity;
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
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas de autorización por rol y por propietario.
 * Se invoca desde @PreAuthorize con el nombre de bean "access".
 */
@Component("access")
@Transactional(readOnly = true)
public class AuthorizationService {

    private final UsuarioRepository usuarioRepository;
    private final TutorRepository tutorRepository;
    private final PadreRepository padreRepository;
    private final EstudianteRepository estudianteRepository;
    private final SesionTutoriaRepository sesionTutoriaRepository;
    private final AsignaturaRepository asignaturaRepository;
    private final ProgresoAcademicoRepository progresoAcademicoRepository;

    public AuthorizationService(UsuarioRepository usuarioRepository,
                                TutorRepository tutorRepository,
                                PadreRepository padreRepository,
                                EstudianteRepository estudianteRepository,
                                SesionTutoriaRepository sesionTutoriaRepository,
                                AsignaturaRepository asignaturaRepository,
                                ProgresoAcademicoRepository progresoAcademicoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.tutorRepository = tutorRepository;
        this.padreRepository = padreRepository;
        this.estudianteRepository = estudianteRepository;
        this.sesionTutoriaRepository = sesionTutoriaRepository;
        this.asignaturaRepository = asignaturaRepository;
        this.progresoAcademicoRepository = progresoAcademicoRepository;
    }

    public boolean isAdmin(Authentication authentication) {
        return hasRole(authentication, "ADMIN");
    }

    public boolean hasRole(Authentication authentication, String rol) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> ("ROLE_" + rol).equals(a.getAuthority()));
    }

    public boolean isSelf(Long idUsuario, Authentication authentication) {
        UsuarioEntity actual = actual(authentication);
        return actual != null && actual.getIdUsuario().equals(idUsuario);
    }

    public boolean isTutorSelf(Long idTutor, Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        TutorEntity tutor = tutorRepository.findByIdTutorAndEstado(idTutor, 1);
        return tutor != null && tutor.getUsuario().getNombreUsuario().equals(authentication.getName());
    }

    public boolean isPadreSelf(Long idPadre, Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        PadreEntity padre = padreRepository.findByIdPadreAndEstado(idPadre, 1);
        return padre != null && padre.getUsuario().getNombreUsuario().equals(authentication.getName());
    }

    public boolean isEstudianteSelf(Long idEstudiante, Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        EstudianteEntity estudiante = estudianteRepository.findByIdEstudianteAndEstado(idEstudiante, 1);
        return estudiante != null && estudiante.getUsuario().getNombreUsuario().equals(authentication.getName());
    }

    public boolean isParentOf(Long idEstudiante, Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        EstudianteEntity estudiante = estudianteRepository.findByIdEstudianteAndEstado(idEstudiante, 1);
        return estudiante != null && estudiante.getPadre() != null
                && estudiante.getPadre().getUsuario().getNombreUsuario().equals(authentication.getName());
    }

    public boolean canAccessEstudiante(Long idEstudiante, Authentication authentication) {
        return isAdmin(authentication)
                || isEstudianteSelf(idEstudiante, authentication)
                || isParentOf(idEstudiante, authentication)
                || isTutorOfStudent(idEstudiante, authentication);
    }

    public boolean isTutorOfStudent(Long idEstudiante, Authentication authentication) {
        return authentication != null
                && sesionTutoriaRepository.countSesionesTutorEstudiante(authentication.getName(), idEstudiante) > 0;
    }

    public boolean canAccessTutor(Long idTutor, Authentication authentication) {
        return isAdmin(authentication) || isTutorSelf(idTutor, authentication);
    }

    public boolean canAccessPadre(Long idPadre, Authentication authentication) {
        return isAdmin(authentication) || isPadreSelf(idPadre, authentication);
    }

    public boolean canAccessSesion(Long idSesion, Authentication authentication) {
        if (isAdmin(authentication)) {
            return true;
        }
        if (authentication == null) {
            return false;
        }
        SesionTutoriaEntity sesion = sesionTutoriaRepository.findByIdSesionAndEstado(idSesion, 1);
        if (sesion == null) {
            return false;
        }
        String username = authentication.getName();
        if (sesion.getTutor().getUsuario().getNombreUsuario().equals(username)) {
            return true;
        }
        if (sesion.getEstudiante().getUsuario().getNombreUsuario().equals(username)) {
            return true;
        }
        return sesion.getEstudiante().getPadre() != null
                && sesion.getEstudiante().getPadre().getUsuario().getNombreUsuario().equals(username);
    }

    public boolean canCreateSession(SesionTutoriaRequest request, Authentication authentication) {
        return isAdmin(authentication)
                || isTutorSelf(request.getIdTutor(), authentication)
                || isEstudianteSelf(request.getIdEstudiante(), authentication)
                || isParentOf(request.getIdEstudiante(), authentication);
    }

    public boolean isTutorUser(Long idUsuario, Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        TutorEntity tutor = tutorRepository.findByUsuarioIdUsuarioAndEstado(idUsuario, 1);
        return tutor != null && tutor.getUsuario().getNombreUsuario().equals(authentication.getName());
    }

    public boolean isTutorId(Long idTutor, Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        TutorEntity tutor = tutorRepository.findByIdTutorAndEstado(idTutor, 1);
        return tutor != null && tutor.getUsuario().getNombreUsuario().equals(authentication.getName());
    }

    public boolean isTutorOfSubject(Long idAsignatura, Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        AsignaturaEntity asignatura = asignaturaRepository.findByIdAsignaturaAndEstado(idAsignatura, 1);
        return asignatura != null
                && asignatura.getTutor().getUsuario().getNombreUsuario().equals(authentication.getName());
    }

    public boolean canManageProgress(Long idAsignatura, Authentication authentication) {
        return isAdmin(authentication) || isTutorOfSubject(idAsignatura, authentication);
    }

    public boolean canAccessProgreso(Long idProgreso, Authentication authentication) {
        if (isAdmin(authentication)) {
            return true;
        }
        ProgresoAcademicoEntity progreso = progresoAcademicoRepository.findByIdProgresoAndEstado(idProgreso, 1);
        if (progreso == null) {
            return false;
        }
        return canAccessEstudiante(progreso.getEstudiante().getIdEstudiante(), authentication)
                || isTutorOfSubject(progreso.getAsignatura().getIdAsignatura(), authentication);
    }

    private UsuarioEntity actual(Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        return usuarioRepository.findByNombreUsuarioAndEstado(authentication.getName(), 1);
    }
}
