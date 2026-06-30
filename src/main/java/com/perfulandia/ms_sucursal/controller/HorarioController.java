package com.perfulandia.ms_sucursal.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.perfulandia.ms_sucursal.model.Horario;
import com.perfulandia.ms_sucursal.service.HorarioService;

@RestController
@RequestMapping("/api/v1/sucursales/{idSucursal}/horarios")
public class HorarioController {

    @Autowired
    private HorarioService horarioService;

    @PutMapping
    public ResponseEntity<Void> actualizarHorarios(@PathVariable Long idSucursal, @RequestBody List<Horario> horarios) {
        horarioService.actualizarHorarios(idSucursal, horarios);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public List<Horario> obtenerHorarios(@PathVariable Long idSucursal) {
        return horarioService.obtenerHorarios(idSucursal);
    }
}
