package com.example.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "te_padre", schema = "upc")
public class PadreEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_padre")
    private Long idPadre;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private UsuarioEntity usuario;

    @Column(name = "direccion", length = 200)
    private String direccion;

    @Column(name = "contacto_emergencia", length = 20)
    private String contactoEmergencia;

    @Column(name = "relacion_con_estudiante", length = 50)
    private String relacionConEstudiante;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    @OneToMany(mappedBy = "padre")
    private List<EstudianteEntity> estudiantes = new ArrayList<>();
}
