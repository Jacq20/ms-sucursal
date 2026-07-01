package com.perfulandia.ms_sucursal.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.perfulandia.ms_sucursal.model.Sucursal;
import com.perfulandia.ms_sucursal.repository.SucursalRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class SucursalService {

    @Autowired
    private SucursalRepository sucursalRepository;

    public Sucursal darAltaSucursal(Sucursal datos) {
        return sucursalRepository.save(datos);
    }

    public Sucursal gestionarSucursal(Long idSucursal, Sucursal datos) {
        Sucursal existente = sucursalRepository.findById(idSucursal)
                .orElseThrow(() -> new RuntimeException("No existe la sucursal"));
        existente.setNombre(datos.getNombre());
        existente.setDireccion(datos.getDireccion());
        existente.setPoliticasLocales(datos.getPoliticasLocales());
        return sucursalRepository.save(existente);
    }

    public List<Sucursal> consultarSucursales() {
        return sucursalRepository.findAll();
    }

    public void asignarPersonal(Long idSucursal, String idUsuario) {
        sucursalRepository.findById(idSucursal)
                .orElseThrow(() -> new RuntimeException("No existe la sucursal"));
    }
}