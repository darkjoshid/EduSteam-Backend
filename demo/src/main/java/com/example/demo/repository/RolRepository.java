package com.example.demo.repository;

import com.example.demo.entity.RolEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RolRepository extends JpaRepository<RolEntity, Long> {

    List<RolEntity> findByEstadoOrderByIdRolAsc(Integer estado);

    RolEntity findByIdRolAndEstado(Long idRol, Integer estado);

    RolEntity findByNombreRolAndEstado(String nombreRol, Integer estado);

    boolean existsByNombreRolAndEstado(String nombreRol, Integer estado);

    boolean existsByNombreRolIgnoreCaseAndEstado(String nombreRol, Integer estado);

    boolean existsByNombreRolAndIdRolNotAndEstado(String nombreRol, Long idRol, Integer estado);

    boolean existsByNombreRolIgnoreCaseAndIdRolNotAndEstado(String nombreRol, Long idRol, Integer estado);
}
