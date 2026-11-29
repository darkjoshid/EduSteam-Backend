package com.example.demo.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CuentaResponse {

    private Long idCuenta;

    private Long idUsuario;

    private String nombreUsuario;

    private String nombreCuenta;

    private LocalDateTime fechaRegistroCuenta;

    private Integer estado;
}
