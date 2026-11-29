package com.example.demo.repository;

import com.example.demo.entity.UsuarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UsuarioRepository extends JpaRepository<UsuarioEntity, Long> {

    List<UsuarioEntity> findByEstadoOrderByIdUsuarioAsc(Integer estado);

    UsuarioEntity findByIdUsuarioAndEstado(Long idUsuario, Integer estado);

    UsuarioEntity findByNombreUsuarioAndEstado(String nombreUsuario, Integer estado);

    UsuarioEntity findByNombreUsuarioIgnoreCaseAndEstado(String nombreUsuario, Integer estado);

    UsuarioEntity findByCorreoElectronicoIgnoreCaseAndEstado(String correoElectronico, Integer estado);

    @Query("select u from UsuarioEntity u join fetch u.rol where u.nombreUsuario = :nombreUsuario and u.estado = 1")
    UsuarioEntity findWithRolByNombreUsuario(@Param("nombreUsuario") String nombreUsuario);

    boolean existsByNombreUsuarioAndEstado(String nombreUsuario, Integer estado);

    boolean existsByNombreUsuarioIgnoreCaseAndEstado(String nombreUsuario, Integer estado);

    boolean existsByCorreoElectronicoIgnoreCaseAndEstado(String correoElectronico, Integer estado);

    boolean existsByNombreUsuarioAndIdUsuarioNotAndEstado(String nombreUsuario, Long idUsuario, Integer estado);

    boolean existsByNombreUsuarioIgnoreCaseAndIdUsuarioNotAndEstado(String nombreUsuario, Long idUsuario, Integer estado);

    boolean existsByCorreoElectronicoIgnoreCaseAndIdUsuarioNotAndEstado(String correoElectronico, Long idUsuario, Integer estado);
}
