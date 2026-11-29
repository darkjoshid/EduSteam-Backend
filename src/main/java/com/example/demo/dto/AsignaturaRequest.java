package com.example.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AsignaturaRequest {

    @NotNull
    private Long idTutor;

    @NotBlank
    @Size(max = 100)
    private String nombre;

    @Size(max = 300)
    private String descripcion;

    @NotNull
    @Min(1)
    @Max(12)
    private Integer nivel;
}
