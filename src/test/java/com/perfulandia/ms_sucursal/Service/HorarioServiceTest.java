package com.perfulandia.ms_sucursal.Service;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.perfulandia.ms_sucursal.model.DiaSemana;
import com.perfulandia.ms_sucursal.model.Horario;
import com.perfulandia.ms_sucursal.model.Sucursal;
import com.perfulandia.ms_sucursal.repository.HorarioRepository;
import com.perfulandia.ms_sucursal.repository.SucursalRepository;
import com.perfulandia.ms_sucursal.service.HorarioService;

@ExtendWith(MockitoExtension.class)
class HorarioServiceTest {

    @Mock
    private HorarioRepository horarioRepository;

    @Mock
    private SucursalRepository sucursalRepository;

    @InjectMocks
    private HorarioService horarioService;

    @Test
    void testActualizarHorarios() {
        // Given
        Sucursal sucursal = new Sucursal(1L, "Meiggs", "Santiago", null, null);
        Horario lunes = new Horario(null, DiaSemana.LUNES, LocalTime.of(9, 0), LocalTime.of(20, 0), null);
        when(sucursalRepository.findById(1L)).thenReturn(Optional.of(sucursal));
        when(horarioRepository.save(any(Horario.class))).thenReturn(lunes);

        // When
        horarioService.actualizarHorarios(1L, Arrays.asList(lunes));

        // Then
        verify(sucursalRepository, times(1)).findById(1L);
        verify(horarioRepository, times(1)).deleteBySucursalId(1L);
        verify(horarioRepository, times(1)).save(any(Horario.class));
    }

    @Test
    void testActualizarHorariosSucursalNoExistente() {
        // Given
        when(sucursalRepository.findById(99L)).thenReturn(Optional.empty());

        // When
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> horarioService.actualizarHorarios(99L, Arrays.asList()));

        // Then
        assertEquals("No existe la sucursal", exception.getMessage());
        verify(horarioRepository, times(0)).deleteBySucursalId(any());
    }

    @Test
    void testObtenerHorarios() {
        // Given
        Sucursal sucursal = new Sucursal(1L, "Meiggs", "Santiago", null, null);
        Horario lunes = new Horario(1L, DiaSemana.LUNES, LocalTime.of(9, 0), LocalTime.of(20, 0), sucursal);
        when(sucursalRepository.findById(1L)).thenReturn(Optional.of(sucursal));
        when(horarioRepository.findBySucursalId(1L)).thenReturn(Arrays.asList(lunes));

        // When
        List<Horario> resultado = horarioService.obtenerHorarios(1L);

        // Then
        assertEquals(1, resultado.size());
        assertEquals(DiaSemana.LUNES, resultado.get(0).getDiaSemana());
        verify(horarioRepository, times(1)).findBySucursalId(1L);
    }

    @Test
    void testObtenerHorariosSucursalNoExistente() {
        // Given
        when(sucursalRepository.findById(99L)).thenReturn(Optional.empty());

        // When
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> horarioService.obtenerHorarios(99L));

        // Then
        assertEquals("No existe la sucursal", exception.getMessage());
    }
}
