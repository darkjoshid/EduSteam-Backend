package com.example.demo.dto;

import com.example.demo.entity.EstadoSesion;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SesionTutoriaResponse {

    private Long idSesion;

    private Long idTutor;

    private String nombreTutor;

    private Long idEstudiante;

    private String nombreEstudiante;

    private Long idAsignatura;

    private String nombreAsignatura;

    private LocalDate fechaSesion;

    private LocalTime horaInicio;

    private LocalTime horaFin;

    private String observaciones;

    private Integer estado;

    private EstadoSesion estadoSesion;
}
