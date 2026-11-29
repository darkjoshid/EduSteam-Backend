package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RolRequest {

    @NotBlank
    @Size(max = 50)
    private String nombreRol;

    @Size(max = 200)
    private String descripcionRol;
}
