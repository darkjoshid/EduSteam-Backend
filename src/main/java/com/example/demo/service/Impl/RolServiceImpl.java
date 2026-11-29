package com.example.demo.service.Impl;

import com.example.demo.dto.RolRequest;
import com.example.demo.dto.RolResponse;
import com.example.demo.entity.RolEntity;
import com.example.demo.repository.RolRepository;
import com.example.demo.service.AuditoriaService;
import com.example.demo.service.RolService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RolServiceImpl implements RolService {

    private final RolRepository rolRepository;
    private final AuditoriaService auditoriaService;

    public RolServiceImpl(RolRepository rolRepository,
                          AuditoriaService auditoriaService) {
        this.rolRepository = rolRepository;
        this.auditoriaService = auditoriaService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RolResponse> listar() {
        return rolRepository.findByEstadoOrderByIdRolAsc(1)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RolResponse buscar(Long id) {
        return convertir(obtenerRol(id));
    }

    @Override
    @Transactional
    public RolResponse registrar(RolRequest request) {
        if (rolRepository.existsByNombreRolIgnoreCaseAndEstado(request.getNombreRol().trim(), 1)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El nombre del rol ya está registrado");
        }
        RolEntity rol = new RolEntity();
        asignarDatos(rol, request);
        rol.setEstado(1);
        RolEntity guardado = rolRepository.save(rol);
        auditoriaService.registrarEvento("POST", "Rol", guardado.getIdRol());
        return convertir(guardado);
    }

    @Override
    @Transactional
    public RolResponse actualizar(Long id, RolRequest request) {
        RolEntity rol = obtenerRol(id);
        if (rolRepository.existsByNombreRolIgnoreCaseAndIdRolNotAndEstado(request.getNombreRol().trim(), id, 1)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El nombre del rol ya está registrado");
        }
        asignarDatos(rol, request);
        RolEntity guardado = rolRepository.save(rol);
        auditoriaService.registrarEvento("PUT", "Rol", id);
        return convertir(guardado);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        RolEntity rol = obtenerRol(id);
        boolean tieneUsuariosActivos = rol.getUsuarios()
                .stream()
                .anyMatch(usuario -> Integer.valueOf(1).equals(usuario.getEstado()));
        if (tieneUsuariosActivos) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar el rol porque tiene usuarios activos");
        }
        rol.setEstado(0);
        rolRepository.save(rol);
        auditoriaService.registrarEvento("DELETE", "Rol", id);
    }

    private RolEntity obtenerRol(Long id) {
        RolEntity rol = rolRepository.findByIdRolAndEstado(id, 1);
        if (rol == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Rol no encontrado");
        }
        return rol;
    }

    private void asignarDatos(RolEntity rol, RolRequest request) {
        rol.setNombreRol(request.getNombreRol().trim());
        rol.setDescripcionRol(request.getDescripcionRol());
    }

    private RolResponse convertir(RolEntity rol) {
        return new RolResponse(
                rol.getIdRol(),
                rol.getNombreRol(),
                rol.getDescripcionRol(),
                rol.getEstado()
        );
    }
}
