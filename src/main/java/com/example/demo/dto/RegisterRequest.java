package com.example.demo.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Registro público. El rol determina qué datos de perfil son obligatorios:
 * ESTUDIANTE -> nivelEscolar y edad; TUTOR -> perfil de tutor; PADRE -> perfil de padre.
 */
@Data
public class RegisterRequest {

    @NotBlank
    @Size(max = 50)
    private String nombreUsuario;

    @NotBlank
    @Size(min = 8, max = 60)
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

    @NotBlank
    private String rol;

    // Datos opcionales del perfil de tutor
    @Size(max = 500)
    private String biografia;

    @Min(0)
    @Max(60)
    private Integer aniosExperiencia;

    @DecimalMin("0.0")
    @DecimalMax("5.0")
    private Double calificacion;

    // Datos opcionales del perfil de estudiante
    @Min(1)
    @Max(12)
    private Integer nivelEscolar;

    @Size(max = 120)
    private String escuela;

    @Min(3)
    @Max(25)
    private Integer edad;

    private Long idPadre;

    // Datos opcionales del perfil de padre
    @Size(max = 200)
    private String direccion;

    @Size(max = 20)
    private String contactoEmergencia;

    @Size(max = 50)
    private String relacionConEstudiante;
}
