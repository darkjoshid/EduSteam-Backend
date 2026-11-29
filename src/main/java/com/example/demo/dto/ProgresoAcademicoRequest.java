package com.example.demo.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProgresoAcademicoRequest {

    @NotNull
    private Long idEstudiante;

    @NotNull
    private Long idAsignatura;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("20.0")
    private Double calificacion;

    @Size(max = 500)
    private String notasProgreso;
}
