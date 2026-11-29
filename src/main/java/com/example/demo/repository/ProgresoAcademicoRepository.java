package com.example.demo.repository;

import com.example.demo.entity.ProgresoAcademicoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProgresoAcademicoRepository extends JpaRepository<ProgresoAcademicoEntity, Long> {

    List<ProgresoAcademicoEntity> findByEstadoOrderByIdProgresoAsc(Integer estado);

    List<ProgresoAcademicoEntity> findByEstudianteIdEstudianteAndEstadoOrderByIdProgresoAsc(Long idEstudiante, Integer estado);

    ProgresoAcademicoEntity findByIdProgresoAndEstado(Long idProgreso, Integer estado);

    boolean existsByEstudianteIdEstudianteAndAsignaturaIdAsignaturaAndEstado(Long idEstudiante, Long idAsignatura, Integer estado);

    boolean existsByEstudianteIdEstudianteAndAsignaturaIdAsignaturaAndIdProgresoNotAndEstado(Long idEstudiante, Long idAsignatura, Long idProgreso, Integer estado);
}
