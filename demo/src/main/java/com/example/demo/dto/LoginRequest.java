package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LoginRequest {

    /** Nombre de usuario o correo electrónico. */
    @NotBlank
    @Size(max = 120)
    private String nombreUsuario;

    @NotBlank
    @Size(max = 60)
    private String contrasenia;
}
