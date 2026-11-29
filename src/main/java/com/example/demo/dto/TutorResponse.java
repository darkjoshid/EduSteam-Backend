package com.example.demo.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TutorResponse {

    private Long idTutor;

    private Long idUsuario;

    private String nombreTutor;

    private String biografia;

    private Integer aniosExperiencia;

    private Double calificacion;

    private Integer estado;

    private List<AsignaturaResumenResponse> asignaturas;
}
