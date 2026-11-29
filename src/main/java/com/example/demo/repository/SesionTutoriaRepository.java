package com.example.demo.repository;

import com.example.demo.entity.EstadoSesion;
import com.example.demo.entity.SesionTutoriaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface SesionTutoriaRepository extends JpaRepository<SesionTutoriaEntity, Long> {

    List<SesionTutoriaEntity> findByEstadoOrderByFechaSesionDescHoraInicioAsc(Integer estado);

    List<SesionTutoriaEntity> findByEstudianteIdEstudianteAndEstadoOrderByFechaSesionDescHoraInicioAsc(Long idEstudiante, Integer estado);

    List<SesionTutoriaEntity> findByTutorIdTutorAndEstadoOrderByFechaSesionDescHoraInicioAsc(Long idTutor, Integer estado);

    List<SesionTutoriaEntity> findByEstudiantePadreIdPadreAndEstadoOrderByFechaSesionDescHoraInicioAsc(Long idPadre, Integer estado);

    SesionTutoriaEntity findByIdSesionAndEstado(Long idSesion, Integer estado);

    @Query("""
            select count(s) from SesionTutoriaEntity s
            where s.estado = 1
              and s.fechaSesion = :fecha
              and s.estadoSesion <> :cancelada
              and (:excluirId is null or s.idSesion <> :excluirId)
              and s.tutor.idTutor = :idTutor
              and s.horaInicio < :horaFin
              and s.horaFin > :horaInicio
            """)
    long countSolapamientosTutor(@Param("idTutor") Long idTutor,
                                 @Param("fecha") LocalDate fecha,
                                 @Param("horaInicio") LocalTime horaInicio,
                                 @Param("horaFin") LocalTime horaFin,
                                 @Param("excluirId") Long excluirId,
                                 @Param("cancelada") EstadoSesion cancelada);

    @Query("""
            select count(s) from SesionTutoriaEntity s
            where s.estado = 1
              and s.fechaSesion = :fecha
              and s.estadoSesion <> :cancelada
              and (:excluirId is null or s.idSesion <> :excluirId)
              and s.estudiante.idEstudiante = :idEstudiante
              and s.horaInicio < :horaFin
              and s.horaFin > :horaInicio
            """)
    long countSolapamientosEstudiante(@Param("idEstudiante") Long idEstudiante,
                                      @Param("fecha") LocalDate fecha,
                                      @Param("horaInicio") LocalTime horaInicio,
                                      @Param("horaFin") LocalTime horaFin,
                                      @Param("excluirId") Long excluirId,
                                      @Param("cancelada") EstadoSesion cancelada);

    @Query("""
            select count(s) from SesionTutoriaEntity s
            where s.estado = 1
              and s.tutor.usuario.nombreUsuario = :username
              and s.estudiante.idEstudiante = :idEstudiante
            """)
    long countSesionesTutorEstudiante(@Param("username") String username,
                                      @Param("idEstudiante") Long idEstudiante);
}
