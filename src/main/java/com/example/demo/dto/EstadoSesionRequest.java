package com.example.demo.dto;

import com.example.demo.entity.EstadoSesion;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EstadoSesionRequest {

    @NotNull
    private EstadoSesion estadoSesion;
}
