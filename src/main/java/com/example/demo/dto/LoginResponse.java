package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    private String token;

    private String tipo;

    private Long idUsuario;

    private String nombreUsuario;

    private String nombreCompleto;

    private String correoElectronico;

    private Long idRol;

    private String nombreRol;

    private Long idEstudiante;

    private Long idTutor;

    private Long idPadre;
}
