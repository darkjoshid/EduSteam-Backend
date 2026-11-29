package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PadreResponse {

    private Long idPadre;

    private Long idUsuario;

    private String nombrePadre;

    private String direccion;

    private String contactoEmergencia;

    private String relacionConEstudiante;

    private Integer estado;
}
