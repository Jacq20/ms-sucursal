package com.perfulandia.ms_sucursal.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.perfulandia.ms_sucursal.model.Sucursal;
import com.perfulandia.ms_sucursal.service.SucursalService;

@RestController
@RequestMapping("/api/v1/sucursales")
public class SucursalController {

    @Autowired
    private SucursalService sucursalService;

    @PostMapping
    public Sucursal darAltaSucursal(@RequestBody Sucursal sucursal) {
        return sucursalService.darAltaSucursal(sucursal);
    }

    @GetMapping
    public List<Sucursal> consultarSucursales() {
        return sucursalService.consultarSucursales();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Sucursal> gestionarSucursal(@PathVariable Long id, @RequestBody Sucursal datos) {
        Sucursal actualizada = sucursalService.gestionarSucursal(id, datos);
        return ResponseEntity.ok(actualizada);
    }

    @PutMapping("/{id}/personal/{idUsuario}")
    public ResponseEntity<Void> asignarPersonal(@PathVariable Long id, @PathVariable String idUsuario) {
        sucursalService.asignarPersonal(id, idUsuario);
        return ResponseEntity.noContent().build();
    }
}
