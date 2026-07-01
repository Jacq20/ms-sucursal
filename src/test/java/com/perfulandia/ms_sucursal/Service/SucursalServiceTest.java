package com.perfulandia.ms_sucursal.Service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.perfulandia.ms_sucursal.model.Sucursal;
import com.perfulandia.ms_sucursal.repository.SucursalRepository;
import com.perfulandia.ms_sucursal.service.SucursalService;

@ExtendWith(MockitoExtension.class)
class SucursalServiceTest {

    @Mock
    private SucursalRepository sucursalRepository;

    @InjectMocks
    private SucursalService sucursalService;

    @Test
    void testDarAltaSucursal() {
        Sucursal nueva = new Sucursal(null, "Sucursal Meiggs", "Barrio Meiggs, Santiago", "Sin politicas", new ArrayList<>());
        Sucursal guardada = new Sucursal(1L, "Sucursal Meiggs", "Barrio Meiggs, Santiago", "Sin politicas", new ArrayList<>());
        when(sucursalRepository.save(any(Sucursal.class))).thenReturn(guardada);

        Sucursal resultado = sucursalService.darAltaSucursal(nueva);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Sucursal Meiggs", resultado.getNombre());
        verify(sucursalRepository, times(1)).save(any(Sucursal.class));
    }

    @Test
    void testConsultarSucursales() {
        Sucursal s1 = new Sucursal(1L, "Meiggs", "Santiago", null, new ArrayList<>());
        Sucursal s2 = new Sucursal(2L, "Concepcion", "Concepcion", null, new ArrayList<>());
        when(sucursalRepository.findAll()).thenReturn(Arrays.asList(s1, s2));

        List<Sucursal> resultado = sucursalService.consultarSucursales();

        assertEquals(2, resultado.size());
        verify(sucursalRepository, times(1)).findAll();
    }

    @Test
    void testGestionarSucursalExistente() {
        Sucursal existente = new Sucursal(1L, "Meiggs", "Santiago", "Politica A", new ArrayList<>());
        Sucursal datosNuevos = new Sucursal(null, "Meiggs Renovada", "Santiago Centro", "Politica B", null);
        Sucursal actualizada = new Sucursal(1L, "Meiggs Renovada", "Santiago Centro", "Politica B", new ArrayList<>());
        when(sucursalRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(sucursalRepository.save(existente)).thenReturn(actualizada);

        Sucursal resultado = sucursalService.gestionarSucursal(1L, datosNuevos);

        assertEquals("Meiggs Renovada", resultado.getNombre());
        verify(sucursalRepository, times(1)).findById(1L);
        verify(sucursalRepository, times(1)).save(existente);
    }

    @Test
    void testGestionarSucursalNoExistente() {
        Sucursal datos = new Sucursal(null, "Ghost", "Sin direccion", null, null);
        when(sucursalRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> sucursalService.gestionarSucursal(99L, datos));

        assertEquals("No existe la sucursal", exception.getMessage());
        verify(sucursalRepository, never()).save(any(Sucursal.class));
    }

    @Test
    void testAsignarPersonalSucursalExistente() {
        Sucursal sucursal = new Sucursal(1L, "Meiggs", "Santiago", null, new ArrayList<>());
        when(sucursalRepository.findById(1L)).thenReturn(Optional.of(sucursal));

        sucursalService.asignarPersonal(1L, "user-001");

        verify(sucursalRepository, times(1)).findById(1L);
    }

    @Test
    void testAsignarPersonalSucursalNoExistente() {
        when(sucursalRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> sucursalService.asignarPersonal(99L, "user-001"));

        assertEquals("No existe la sucursal", exception.getMessage());
    }
}