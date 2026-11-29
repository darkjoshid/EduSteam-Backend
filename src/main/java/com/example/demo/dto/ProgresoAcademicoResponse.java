package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProgresoAcademicoResponse {

    private Long idProgreso;

    private Long idEstudiante;

    private String nombreEstudiante;

    private Long idAsignatura;

    private String nombreAsignatura;

    private Double calificacion;

    private String notasProgreso;

    private Integer estado;
}
