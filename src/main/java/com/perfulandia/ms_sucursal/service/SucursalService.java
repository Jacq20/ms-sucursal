package com.perfulandia.ms_sucursal.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.perfulandia.ms_sucursal.dto.UsuarioDTO;
import com.perfulandia.ms_sucursal.model.Sucursal;
import com.perfulandia.ms_sucursal.repository.SucursalRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class SucursalService {
    
    @Autowired
    private SucursalRepository sucursalRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${ms.usuarios.url:http://localhost:8081}")
    private String msUsuariosUrl;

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

        // Antes de asignar, se confirma vía HTTP que el usuario exista en
        // ms-usuarios (cada microservicio es dueño exclusivo de sus datos,
        // por eso no se consulta su base de datos directamente).
        try {
            UsuarioDTO usuario = restTemplate.getForObject(
                    msUsuariosUrl + "/api/v1/usuarios/" + idUsuario, UsuarioDTO.class);
            if (usuario == null) {
                throw new RuntimeException("No existe el usuario a asignar");
            }
        } catch (RestClientException e) {
            throw new RuntimeException("No existe el usuario a asignar");
        }
    }
}
