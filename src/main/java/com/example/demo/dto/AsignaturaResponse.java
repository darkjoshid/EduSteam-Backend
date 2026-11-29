package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AsignaturaResponse {

    private Long idAsignatura;

    private Long idTutor;

    private String nombreTutor;

    private String nombre;

    private String descripcion;

    private Integer nivel;

    private Integer estado;
}
