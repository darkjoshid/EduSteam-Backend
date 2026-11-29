package com.example.demo.repository;

import com.example.demo.entity.TutorEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TutorRepository extends JpaRepository<TutorEntity, Long> {

    List<TutorEntity> findByEstadoOrderByIdTutorAsc(Integer estado);

    Page<TutorEntity> findByEstado(Integer estado, Pageable pageable);

    TutorEntity findByIdTutorAndEstado(Long idTutor, Integer estado);

    TutorEntity findByUsuarioIdUsuarioAndEstado(Long idUsuario, Integer estado);

    boolean existsByUsuarioIdUsuarioAndEstado(Long idUsuario, Integer estado);

    boolean existsByUsuarioIdUsuarioAndEstadoAndIdTutorNot(Long idUsuario, Integer estado, Long idTutor);

    @Query("""
        select distinct t from TutorEntity t
        join t.asignaturas a
        where t.estado = 1 and a.estado = 1
          and (:materia is null or :materia = '' or lower(a.nombre) like lower(concat('%', cast(:materia as string), '%')))
          and (:nivel is null or a.nivel = :nivel)
        order by t.idTutor
        """)
    List<TutorEntity> buscar(@Param("materia") String materia, @Param("nivel") Integer nivel);
}
