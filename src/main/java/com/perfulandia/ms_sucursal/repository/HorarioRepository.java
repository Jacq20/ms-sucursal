package com.perfulandia.ms_sucursal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.perfulandia.ms_sucursal.model.Horario;

@Repository
public interface HorarioRepository extends JpaRepository<Horario, Long> {
    List<Horario> findBySucursalId(Long idSucursal);

    void deleteBySucursalId(Long idSucursal);
}
