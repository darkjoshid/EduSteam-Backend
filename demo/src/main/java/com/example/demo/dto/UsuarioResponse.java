package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResponse {

    private Long idUsuario;

    private Long idRol;

    private String nombreRol;

    private String nombreUsuario;

    private String nombre;

    private String apellido;

    private String correoElectronico;

    private Integer estado;
}
