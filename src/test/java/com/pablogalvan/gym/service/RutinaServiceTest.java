package com.pablogalvan.gym.service;

import com.pablogalvan.gym.model.*;
import com.pablogalvan.gym.repository.EjercicioRepository;
import com.pablogalvan.gym.repository.RutinaRepository;
import com.pablogalvan.gym.repository.SocioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RutinaServiceTest {

    @Mock
    private RutinaRepository rutinaRepository;

    @Mock
    private EjercicioRepository ejercicioRepository;

    @Mock
    private SocioRepository socioRepository;

    @InjectMocks
    private RutinaService rutinaService;

    @Test
    void crearRutina_vinculaSocioYEjerciciosReales() {
        Socio socio = new Socio();
        socio.setId(1L);

        Ejercicio pressBanca = new Ejercicio("Press Banca");
        pressBanca.setId(10L);

        RutinaEjercicio item = new RutinaEjercicio();
        Ejercicio ref = new Ejercicio();
        ref.setId(10L);
        item.setEjercicio(ref);
        item.setSeries(4);
        item.setRepeticiones(10);

        Rutina rutina = new Rutina("Fuerza Tren Superior");
        rutina.getEjercicios().add(item);

        when(socioRepository.findById(1L)).thenReturn(Optional.of(socio));
        when(ejercicioRepository.findById(10L)).thenReturn(Optional.of(pressBanca));
        when(rutinaRepository.save(any(Rutina.class))).thenAnswer(inv -> inv.getArgument(0));

        Rutina creada = rutinaService.crearRutina(1L, rutina);

        assertEquals(socio, creada.getSocio());
        assertEquals(1, creada.getEjercicios().size());
        assertEquals("Press Banca", creada.getEjercicios().get(0).getEjercicio().getNombre());
        verify(rutinaRepository).save(rutina);
    }

    @Test
    void crearRutina_cuandoSocioNoExiste_lanzaExcepcion() {
        when(socioRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> rutinaService.crearRutina(99L, new Rutina("Cardio")));

        assertEquals("Socio no existe", ex.getMessage());
        verify(rutinaRepository, never()).save(any());
    }

    @Test
    void obtenerRutinasDeSocio_cuandoSocioExiste_retornaLista() {
        Rutina rutina = new Rutina("Piernas");
        when(socioRepository.existsById(1L)).thenReturn(true);
        when(rutinaRepository.findBySocioId(1L)).thenReturn(List.of(rutina));

        List<Rutina> resultado = rutinaService.obtenerRutinasDeSocio(1L);

        assertEquals(1, resultado.size());
        assertEquals("Piernas", resultado.get(0).getNombre());
    }

    @Test
    void actualizarRutina_actualizaNombreYEjercicios() {
        Rutina existente = new Rutina("Rutina Vieja");
        existente.setId(5L);

        Ejercicio sentadilla = new Ejercicio("Sentadilla");
        sentadilla.setId(20L);

        RutinaEjercicioDTO eDto = new RutinaEjercicioDTO();
        eDto.setEjercicioId(20L);
        eDto.setSeries(4);
        eDto.setRepeticiones(12);
        eDto.setDescripcion("Controlar bajada");

        RutinaUpdateDTO dto = new RutinaUpdateDTO();
        dto.setNombre("Rutina Piernas Actualizada");
        dto.setEjercicios(List.of(eDto));

        when(rutinaRepository.findById(5L)).thenReturn(Optional.of(existente));
        when(ejercicioRepository.findById(20L)).thenReturn(Optional.of(sentadilla));
        when(rutinaRepository.save(any(Rutina.class))).thenAnswer(inv -> inv.getArgument(0));

        Rutina actualizada = rutinaService.actualizarRutina(5L, dto);

        assertEquals("Rutina Piernas Actualizada", actualizada.getNombre());
        assertEquals(1, actualizada.getEjercicios().size());
        assertEquals(12, actualizada.getEjercicios().get(0).getRepeticiones());
    }
}
