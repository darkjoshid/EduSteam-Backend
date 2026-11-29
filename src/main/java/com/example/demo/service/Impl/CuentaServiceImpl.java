package com.example.demo.service.Impl;

import com.example.demo.dto.CuentaRequest;
import com.example.demo.dto.CuentaResponse;
import com.example.demo.entity.CuentaEntity;
import com.example.demo.entity.UsuarioEntity;
import com.example.demo.repository.CuentaRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.AuditoriaService;
import com.example.demo.service.CuentaService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CuentaServiceImpl implements CuentaService {

    private final CuentaRepository cuentaRepository;
    private final UsuarioRepository usuarioRepository;
    private final AuditoriaService auditoriaService;

    public CuentaServiceImpl(CuentaRepository cuentaRepository,
                             UsuarioRepository usuarioRepository,
                             AuditoriaService auditoriaService) {
        this.cuentaRepository = cuentaRepository;
        this.usuarioRepository = usuarioRepository;
        this.auditoriaService = auditoriaService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CuentaResponse> listar() {
        return cuentaRepository.findByEstadoOrderByIdCuentaAsc(1)
                .stream()
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CuentaResponse buscar(Long id) {
        return convertir(obtenerCuenta(id));
    }

    @Override
    @Transactional
    public CuentaResponse registrar(CuentaRequest request) {
        CuentaEntity cuenta = new CuentaEntity();
        asignarDatos(cuenta, request);
        cuenta.setFechaRegistroCuenta(LocalDateTime.now());
        cuenta.setEstado(1);
        CuentaEntity guardado = cuentaRepository.save(cuenta);
        auditoriaService.registrarEvento("POST", "Cuenta", guardado.getIdCuenta());
        return convertir(guardado);
    }

    @Override
    @Transactional
    public CuentaResponse actualizar(Long id, CuentaRequest request) {
        CuentaEntity cuenta = obtenerCuenta(id);
        asignarDatos(cuenta, request);
        CuentaEntity guardado = cuentaRepository.save(cuenta);
        auditoriaService.registrarEvento("PUT", "Cuenta", id);
        return convertir(guardado);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        CuentaEntity cuenta = obtenerCuenta(id);
        cuenta.setEstado(0);
        cuentaRepository.save(cuenta);
        auditoriaService.registrarEvento("DELETE", "Cuenta", id);
    }

    private CuentaEntity obtenerCuenta(Long id) {
        CuentaEntity cuenta = cuentaRepository.findByIdCuentaAndEstado(id, 1);
        if (cuenta == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cuenta no encontrada");
        }
        return cuenta;
    }

    private UsuarioEntity obtenerUsuario(Long id) {
        UsuarioEntity usuario = usuarioRepository.findByIdUsuarioAndEstado(id, 1);
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuario no encontrado o inactivo");
        }
        return usuario;
    }

    private void asignarDatos(CuentaEntity cuenta, CuentaRequest request) {
        cuenta.setUsuario(obtenerUsuario(request.getIdUsuario()));
        cuenta.setNombreCuenta(request.getNombreCuenta().trim());
    }

    private CuentaResponse convertir(CuentaEntity cuenta) {
        return new CuentaResponse(
                cuenta.getIdCuenta(),
                cuenta.getUsuario().getIdUsuario(),
                cuenta.getUsuario().getNombreUsuario(),
                cuenta.getNombreCuenta(),
                cuenta.getFechaRegistroCuenta(),
                cuenta.getEstado()
        );
    }
}