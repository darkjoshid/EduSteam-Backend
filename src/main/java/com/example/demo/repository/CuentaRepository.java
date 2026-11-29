package com.example.demo.repository;

import com.example.demo.entity.CuentaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CuentaRepository extends JpaRepository<CuentaEntity, Long> {

    List<CuentaEntity> findByEstadoOrderByIdCuentaAsc(Integer estado);

    CuentaEntity findByIdCuentaAndEstado(Long idCuenta, Integer estado);
}
