package com.perfulandia.ms_sucursal.Controller;

import static org.mockito.ArgumentMatchers.*;

import java.util.ArrayList;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


import com.perfulandia.ms_sucursal.controller.SucursalController;
import com.perfulandia.ms_sucursal.model.Sucursal;
import com.perfulandia.ms_sucursal.service.SucursalService;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest(SucursalController.class)
@ActiveProfiles("test")
public class SucursalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SucursalService sucursalService;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testDarAltaSucursal() throws Exception {
        // Given
        Sucursal nueva = new Sucursal(null, "Meiggs", "Santiago", "Politica A", new ArrayList<>());
        Sucursal guardada = new Sucursal(1L, "Meiggs", "Santiago", "Politica A", new ArrayList<>());
        Mockito.when(sucursalService.darAltaSucursal(any(Sucursal.class))).thenReturn(guardada);

        // When - Then
        mockMvc.perform(post("/api/v1/sucursales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nueva)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nombre").value("Meiggs"));
    }

    @Test
    void testConsultarSucursales() throws Exception {
        // Given
        Sucursal s1 = new Sucursal(1L, "Meiggs", "Santiago", null, new ArrayList<>());
        Sucursal s2 = new Sucursal(2L, "Concepcion", "Concepcion", null, new ArrayList<>());
        Mockito.when(sucursalService.consultarSucursales()).thenReturn(Arrays.asList(s1, s2));

        // When - Then
        mockMvc.perform(get("/api/v1/sucursales"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nombre", is("Meiggs")));
    }

    @Test
    void testGestionarSucursal() throws Exception {
        // Given
        Sucursal actualizada = new Sucursal(1L, "Meiggs Renovada", "Santiago Centro", "Politica B", new ArrayList<>());
        Mockito.when(sucursalService.gestionarSucursal(eq(1L), any(Sucursal.class))).thenReturn(actualizada);

        // When - Then
        mockMvc.perform(put("/api/v1/sucursales/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actualizada)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Meiggs Renovada"));
    }

    @Test
    void testGestionarSucursalInexistente() throws Exception {
        // Given
        Sucursal datos = new Sucursal(null, "Ghost", "Sin direccion", null, null);
        Mockito.when(sucursalService.gestionarSucursal(eq(99L), any(Sucursal.class)))
                .thenThrow(new RuntimeException("No existe la sucursal"));

        // When - Then
        mockMvc.perform(put("/api/v1/sucursales/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(datos)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testAsignarPersonal() throws Exception {
        // Given
        Mockito.doNothing().when(sucursalService).asignarPersonal(1L, "user-001");

        // When - Then
        mockMvc.perform(put("/api/v1/sucursales/1/personal/user-001"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testAsignarPersonalSucursalInexistente() throws Exception {
        // Given
        Mockito.doThrow(new RuntimeException("No existe la sucursal"))
                .when(sucursalService).asignarPersonal(99L, "user-001");

        // When - Then
        mockMvc.perform(put("/api/v1/sucursales/99/personal/user-001"))
                .andExpect(status().isNotFound());
    }
}

