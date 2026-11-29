package com.example.demo.repository;

import com.example.demo.entity.PadreEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PadreRepository extends JpaRepository<PadreEntity, Long> {

    List<PadreEntity> findByEstadoOrderByIdPadreAsc(Integer estado);

    PadreEntity findByIdPadreAndEstado(Long idPadre, Integer estado);

    PadreEntity findByUsuarioIdUsuarioAndEstado(Long idUsuario, Integer estado);

    boolean existsByUsuarioIdUsuarioAndEstado(Long idUsuario, Integer estado);

    boolean existsByUsuarioIdUsuarioAndEstadoAndIdPadreNot(Long idUsuario, Integer estado, Long idPadre);
}
