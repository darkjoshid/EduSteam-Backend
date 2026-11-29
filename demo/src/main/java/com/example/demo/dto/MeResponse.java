package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Datos del usuario autenticado, incluidos los identificadores de sus perfiles.
 * Permite al frontend Angular saber qué dashboard mostrar sin consultar listados completos.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MeResponse {

    private Long idUsuario;

    private String nombreUsuario;

    private String nombreCompleto;

    private String correoElectronico;

    private Long idRol;

    private String nombreRol;

    private Long idEstudiante;

    private Long idTutor;

    private Long idPadre;

    private Integer estado;
}
