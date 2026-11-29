package com.example.demo.repository;

import com.example.demo.entity.AuditoriaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditoriaRepository extends JpaRepository<AuditoriaEntity, Long> {

    List<AuditoriaEntity> findByEstadoOrderByIdAuditoriaAsc(Integer estado);

    AuditoriaEntity findByIdAuditoriaAndEstado(Long idAuditoria, Integer estado);
}
