package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstudianteResponse {

    private Long idEstudiante;

    private Long idPadre;

    private String nombrePadre;

    private Long idUsuario;

    private String nombreEstudiante;

    private Integer nivelEscolar;

    private String escuela;

    private Integer edad;

    private Integer estado;
}
