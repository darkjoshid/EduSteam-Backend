package com.example.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class EstudianteRequest {

    /**
     * Opcional: permite el autorregistro de estudiantes mayores de edad o sin apoderado.
     */
    private Long idPadre;

    @NotNull
    private Long idUsuario;

    @NotNull
    @Min(1)
    @Max(12)
    private Integer nivelEscolar;

    @Size(max = 120)
    private String escuela;

    @NotNull
    @Min(3)
    @Max(25)
    private Integer edad;
}
