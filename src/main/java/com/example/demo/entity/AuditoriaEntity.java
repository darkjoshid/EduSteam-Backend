package com.example.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "ta_auditoria", schema = "upc")
public class AuditoriaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_auditoria")
    private Long idAuditoria;

    @Column(name = "metodo", length = 10)
    private String metodo;

    @Column(name = "entidad", length = 50)
    private String entidad;

    @Column(name = "id_entidad")
    private Long idEntidad;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario_registro", nullable = false)
    private UsuarioEntity usuarioRegistro;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_editar")
    private UsuarioEntity usuarioEditar;

    @Column(name = "fecha_editar")
    private LocalDateTime fechaEditar;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_eliminar")
    private UsuarioEntity usuarioEliminar;

    @Column(name = "fecha_eliminar")
    private LocalDateTime fechaEliminar;

    @Column(name = "estado", nullable = false)
    private Integer estado;
}
