package com.example.demo.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TutorRequest {

    @NotNull
    private Long idUsuario;

    @Size(max = 500)
    private String biografia;

    @NotNull
    @Min(0)
    @Max(60)
    private Integer aniosExperiencia;

    @DecimalMin("0.0")
    @DecimalMax("5.0")
    private Double calificacion;
}
