package com.perfulandia.ms_sucursal.Controller;

import java.time.LocalTime;
import java.util.Arrays;

import static org.hamcrest.Matchers.hasSize;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.perfulandia.ms_sucursal.controller.HorarioController;
import com.perfulandia.ms_sucursal.model.DiaSemana;
import com.perfulandia.ms_sucursal.model.Horario;
import com.perfulandia.ms_sucursal.service.HorarioService;

import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;



@WebMvcTest(HorarioController.class)
@ActiveProfiles("test")
public class HorarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HorarioService horarioService;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testActualizarHorarios() throws Exception {
        // Given
        Horario lunes = new Horario(null, DiaSemana.LUNES, LocalTime.of(9, 0), LocalTime.of(20, 0), null);
        Mockito.doNothing().when(horarioService).actualizarHorarios(1L, Arrays.asList(lunes));

        // When - Then
        mockMvc.perform(put("/api/v1/sucursales/1/horarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Arrays.asList(lunes))))
                .andExpect(status().isNoContent());
    }

    @Test
    void testObtenerHorarios() throws Exception {
        // Given
        Horario lunes = new Horario(1L, DiaSemana.LUNES, LocalTime.of(9, 0), LocalTime.of(20, 0), null);
        Mockito.when(horarioService.obtenerHorarios(1L)).thenReturn(Arrays.asList(lunes));

        // When - Then
        mockMvc.perform(get("/api/v1/sucursales/1/horarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].diaSemana").value("LUNES"));
    }
}
