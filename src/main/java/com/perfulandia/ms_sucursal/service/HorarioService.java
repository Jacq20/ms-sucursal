package com.perfulandia.ms_sucursal.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.perfulandia.ms_sucursal.model.Horario;
import com.perfulandia.ms_sucursal.model.Sucursal;
import com.perfulandia.ms_sucursal.repository.HorarioRepository;
import com.perfulandia.ms_sucursal.repository.SucursalRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class HorarioService {

    @Autowired
    private HorarioRepository horarioRepository;

    @Autowired
    private SucursalRepository sucursalRepository;

    public void actualizarHorarios(Long idSucursal, List<Horario> horarios) {
        Sucursal sucursal = sucursalRepository.findById(idSucursal)
                .orElseThrow(() -> new RuntimeException("No existe la sucursal"));

        horarioRepository.deleteBySucursalId(idSucursal);

        for (Horario horario : horarios) {
            horario.setId(null);
            horario.setSucursal(sucursal);
            horarioRepository.save(horario);
        }
    }

    public List<Horario> obtenerHorarios(Long idSucursal) {
        sucursalRepository.findById(idSucursal)
                .orElseThrow(() -> new RuntimeException("No existe la sucursal"));
        return horarioRepository.findBySucursalId(idSucursal);
    }
}
