package com.example.demo.repository;

import com.example.demo.entity.EstudianteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EstudianteRepository extends JpaRepository<EstudianteEntity, Long> {

    List<EstudianteEntity> findByEstadoOrderByIdEstudianteAsc(Integer estado);

    EstudianteEntity findByIdEstudianteAndEstado(Long idEstudiante, Integer estado);

    EstudianteEntity findByUsuarioIdUsuarioAndEstado(Long idUsuario, Integer estado);

    List<EstudianteEntity> findByPadreIdPadreAndEstadoOrderByIdEstudianteAsc(Long idPadre, Integer estado);

    boolean existsByUsuarioIdUsuarioAndEstado(Long idUsuario, Integer estado);

    boolean existsByUsuarioIdUsuarioAndEstadoAndIdEstudianteNot(Long idUsuario, Integer estado, Long idEstudiante);
}
