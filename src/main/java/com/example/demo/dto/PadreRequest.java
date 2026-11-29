package com.example.demo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PadreRequest {

    @NotNull
    private Long idUsuario;

    @Size(max = 200)
    private String direccion;

    @Size(max = 20)
    private String contactoEmergencia;

    @Size(max = 50)
    private String relacionConEstudiante;
}
