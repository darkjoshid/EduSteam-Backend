package com.example.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UsuarioRequest {

    @NotNull
    private Long idRol;

    @NotBlank
    @Size(max = 50)
    private String nombreUsuario;

    /**
     * Obligatoria al crear. En la actualización puede ser null o vacía para conservar la actual.
     * La longitud mínima se valida en el servicio para permitir ese caso de uso.
     */
    @Size(max = 60)
    private String contrasenia;

    @NotBlank
    @Size(max = 80)
    private String nombre;

    @NotBlank
    @Size(max = 80)
    private String apellido;

    @NotBlank
    @Email
    @Size(max = 120)
    private String correoElectronico;
}
