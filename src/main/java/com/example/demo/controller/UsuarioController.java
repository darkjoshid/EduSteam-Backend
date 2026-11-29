package com.example.demo.controller;

import com.example.demo.dto.UsuarioRequest;
import com.example.demo.dto.UsuarioResponse;
import com.example.demo.service.UsuarioService;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.entity.UsuarioEntity;
import org.springframework.security.core.Authentication;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Controlador de usuarios", description = "Administración de usuarios. Solo ADMIN.")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;

    public UsuarioController(UsuarioService usuarioService, UsuarioRepository usuarioRepository) {
        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
    }


    @Operation(summary = "Consultar mi perfil")
    @GetMapping("/mi-perfil")
    @PreAuthorize("isAuthenticated()")
    public UsuarioResponse miPerfil(Authentication authentication) {
        UsuarioEntity usuario = usuarioRepository.findWithRolByNombreUsuario(authentication.getName());
        if (usuario == null) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        return new UsuarioResponse(usuario.getIdUsuario(), usuario.getRol().getIdRol(), usuario.getRol().getNombreRol(),
                usuario.getNombreUsuario(), usuario.getNombre(), usuario.getApellido(), usuario.getCorreoElectronico(), usuario.getEstado());
    }

    @Operation(summary = "Actualizar mis datos de perfil")
    @PutMapping("/mi-perfil")
    @PreAuthorize("isAuthenticated()")
    public UsuarioResponse actualizarMiPerfil(@Valid @RequestBody UsuarioRequest request, Authentication authentication) {
        UsuarioEntity usuario = usuarioRepository.findWithRolByNombreUsuario(authentication.getName());
        if (usuario == null) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        if (!usuario.getRol().getIdRol().equals(request.getIdRol())) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes cambiar tu propio rol");
        }
        return usuarioService.actualizar(usuario.getIdUsuario(), request);
    }

    @Operation(summary = "Listar registros", description = "Obtiene la lista completa de registros disponibles")
    @GetMapping
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @Operation(summary = "Buscar por ID", description = "Obtiene los detalles de un registro específico según su identificador")
    @GetMapping("/{id}")
    public UsuarioResponse buscar(@PathVariable Long id) {
        return usuarioService.buscar(id);
    }

    @Operation(summary = "Registrar nuevo", description = "Crea y guarda un nuevo registro en el sistema")
    @PostMapping
    public ResponseEntity<UsuarioResponse> registrar(
            @Valid @RequestBody UsuarioRequest request) {
        UsuarioResponse creado = usuarioService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @Operation(summary = "Actualizar registro", description = "Modifica los datos de un registro existente según su identificador")
    @PutMapping("/{id}")
    public UsuarioResponse actualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioRequest request) {
        return usuarioService.actualizar(id, request);
    }

    @Operation(summary = "Eliminar registro", description = "Elimina o desactiva un registro existente según su identificador")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {

        usuarioService.eliminar(id);
    }
}
