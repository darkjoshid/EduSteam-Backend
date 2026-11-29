package com.example.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "te_estudiante", schema = "upc")
public class EstudianteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_estudiante")
    private Long idEstudiante;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "id_padre", nullable = true)
    private PadreEntity padre;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private UsuarioEntity usuario;

    @Column(name = "nivel_escolar", nullable = false)
    private Integer nivelEscolar;

    @Column(name = "escuela", length = 120)
    private String escuela;

    @Column(name = "edad", nullable = false)
    private Integer edad;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    @OneToMany(mappedBy = "estudiante")
    private List<SesionTutoriaEntity> sesiones = new ArrayList<>();

    @OneToMany(mappedBy = "estudiante")
    private List<ProgresoAcademicoEntity> progresos = new ArrayList<>();
}
