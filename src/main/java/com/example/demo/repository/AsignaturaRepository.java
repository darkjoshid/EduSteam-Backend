package com.example.demo.repository;

import com.example.demo.entity.AsignaturaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AsignaturaRepository extends JpaRepository<AsignaturaEntity, Long> {

    List<AsignaturaEntity> findByEstadoOrderByIdAsignaturaAsc(Integer estado);

    List<AsignaturaEntity> findByTutorIdTutorAndEstadoOrderByIdAsignaturaAsc(Long idTutor, Integer estado);

    AsignaturaEntity findByIdAsignaturaAndEstado(Long idAsignatura, Integer estado);

    boolean existsByTutorIdTutorAndNombreIgnoreCaseAndNivelAndEstado(Long idTutor, String nombre, Integer nivel, Integer estado);

    boolean existsByTutorIdTutorAndNombreIgnoreCaseAndNivelAndIdAsignaturaNotAndEstado(Long idTutor, String nombre, Integer nivel, Long idAsignatura, Integer estado);
}
