package com.example.demo.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditoriaResponse {

    private Long idAuditoria;

    private String metodo;

    private String entidad;

    private Long idEntidad;

    private Long idUsuarioRegistro;

    private String usuarioRegistro;

    private LocalDateTime fechaRegistro;

    private Long idUsuarioEditar;

    private String usuarioEditar;

    private LocalDateTime fechaEditar;

    private Long idUsuarioEliminar;

    private String usuarioEliminar;

    private LocalDateTime fechaEliminar;

    private Integer estado;
}
