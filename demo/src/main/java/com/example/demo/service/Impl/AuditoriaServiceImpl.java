package com.example.demo.service.Impl;

import com.example.demo.dto.AuditoriaResponse;
import com.example.demo.entity.AuditoriaEntity;
import com.example.demo.entity.UsuarioEntity;
import com.example.demo.repository.AuditoriaRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.AuditoriaService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditoriaServiceImpl implements AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public AuditoriaServiceImpl(AuditoriaRepository auditoriaRepository,
                                UsuarioRepository usuarioRepository) {
        this.auditoriaRepository = auditoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditoriaResponse> listar() {
        return auditoriaRepository.findByEstadoOrderByIdAuditoriaAsc(1)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AuditoriaResponse buscar(Long id) {
        return convertir(obtenerAuditoria(id));
    }

    @Override
    @Transactional
    public void registrarEvento(String metodo, String entidad, Long idEntidad) {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion == null || !autenticacion.isAuthenticated()
                || "anonymousUser".equals(autenticacion.getName())) {
            return;
        }

        UsuarioEntity usuario = usuarioRepository.findByNombreUsuarioAndEstado(
                autenticacion.getName(), 1);
        if (usuario == null) {
            return;
        }

        LocalDateTime ahora = LocalDateTime.now();
        AuditoriaEntity auditoria = new AuditoriaEntity();
        auditoria.setMetodo(metodo);
        auditoria.setEntidad(entidad);
        auditoria.setIdEntidad(idEntidad);
        auditoria.setUsuarioRegistro(usuario);
        auditoria.setFechaRegistro(ahora);
        auditoria.setEstado(1);

        if ("PUT".equalsIgnoreCase(metodo) || "PATCH".equalsIgnoreCase(metodo)) {
            auditoria.setUsuarioEditar(usuario);
            auditoria.setFechaEditar(ahora);
        } else if ("DELETE".equalsIgnoreCase(metodo)) {
            auditoria.setUsuarioEliminar(usuario);
            auditoria.setFechaEliminar(ahora);
        }

        auditoriaRepository.save(auditoria);
    }

    private AuditoriaEntity obtenerAuditoria(Long id) {
        AuditoriaEntity auditoria = auditoriaRepository.findByIdAuditoriaAndEstado(id, 1);
        if (auditoria == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Auditoría no encontrada");
        }
        return auditoria;
    }

    private AuditoriaResponse convertir(AuditoriaEntity auditoria) {
        UsuarioEntity registro = auditoria.getUsuarioRegistro();
        UsuarioEntity editar = auditoria.getUsuarioEditar();
        UsuarioEntity eliminar = auditoria.getUsuarioEliminar();
        return new AuditoriaResponse(
                auditoria.getIdAuditoria(),
                auditoria.getMetodo(),
                auditoria.getEntidad(),
                auditoria.getIdEntidad(),
                registro.getIdUsuario(),
                registro.getNombreUsuario(),
                auditoria.getFechaRegistro(),
                editar != null ? editar.getIdUsuario() : null,
                editar != null ? editar.getNombreUsuario() : null,
                auditoria.getFechaEditar(),
                eliminar != null ? eliminar.getIdUsuario() : null,
                eliminar != null ? eliminar.getNombreUsuario() : null,
                auditoria.getFechaEliminar(),
                auditoria.getEstado()
        );
    }
}
