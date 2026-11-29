package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AsignaturaResumenResponse {

    private Long idAsignatura;

    private String nombre;

    private Integer nivel;
}
