package com.example.demo.dto;

import com.example.demo.entity.EstadoSesion;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Data;

@Data
public class SesionTutoriaRequest {

    @NotNull
    private Long idTutor;

    @NotNull
    private Long idEstudiante;

    @NotNull
    private Long idAsignatura;

    @NotNull
    private LocalDate fechaSesion;

    @NotNull
    private LocalTime horaInicio;

    @NotNull
    private LocalTime horaFin;

    @Size(max = 500)
    private String observaciones;

    /**
     * Opcional. En la creación se fuerza PROGRAMADA; en la actualización permite
     * cambiar el ciclo de vida (CONFIRMADA, COMPLETADA, CANCELADA).
     */
    private EstadoSesion estadoSesion;
}
