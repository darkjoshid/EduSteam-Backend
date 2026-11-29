package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CuentaRequest {

    @NotNull
    private Long idUsuario;

    @NotBlank
    @Size(max = 100)
    private String nombreCuenta;
}
