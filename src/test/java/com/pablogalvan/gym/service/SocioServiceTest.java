package com.pablogalvan.gym.service;

import com.pablogalvan.gym.model.Socio;
import com.pablogalvan.gym.model.SocioUpdateDTO;
import com.pablogalvan.gym.repository.SocioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SocioServiceTest {

    @Mock
    private SocioRepository repo;

    @InjectMocks
    private SocioService socioService;

    private Socio socioBase;

    @BeforeEach
    void setUp() {
        socioBase = new Socio();
        socioBase.setId(1L);
        socioBase.setDni(40123456L);
        socioBase.setNombre("Juan");
        socioBase.setApellido("Pérez");
        socioBase.setTelefono("1155551234");
        socioBase.setActivo(false);
        socioBase.setFechaInscripcion(LocalDate.of(2025, 1, 10));
    }

    @Test
    void listar_devuelveTodosLosSocios() {
        when(repo.findAll()).thenReturn(List.of(socioBase));

        List<Socio> resultado = socioService.listar();

        assertEquals(1, resultado.size());
        assertEquals("Juan", resultado.get(0).getNombre());
        verify(repo).findAll();
    }

    @Test
    void guardar_persisteSocioCorrectamente() {
        when(repo.save(socioBase)).thenReturn(socioBase);

        Socio guardado = socioService.guardar(socioBase);

        assertNotNull(guardado);
        assertEquals(40123456L, guardado.getDni());
        verify(repo).save(socioBase);
    }

    @Test
    void findById_cuandoNoExiste_lanzaExcepcion() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> socioService.findById(99L));
        assertEquals("Socio no encontrado", ex.getMessage());
    }

    @Test
    void actualizarSocio_alActivarCuota_actualizaFechaInscripcion() {
        SocioUpdateDTO dto = new SocioUpdateDTO();
        dto.setActivo(true);
        dto.setTelefono("1199998888");

        when(repo.findById(1L)).thenReturn(Optional.of(socioBase));
        when(repo.save(any(Socio.class))).thenAnswer(inv -> inv.getArgument(0));

        Socio actualizado = socioService.actualizarSocio(1L, dto);

        assertTrue(actualizado.isActivo());
        assertEquals(LocalDate.now(), actualizado.getFechaInscripcion());
        assertEquals("1199998888", actualizado.getTelefono());
    }

    @Test
    void actualizarSocio_conActivoNull_noLanzaNullPointerException() {
        SocioUpdateDTO dto = new SocioUpdateDTO();
        dto.setNombre("Carlos");

        when(repo.findById(1L)).thenReturn(Optional.of(socioBase));
        when(repo.save(any(Socio.class))).thenAnswer(inv -> inv.getArgument(0));

        Socio actualizado = socioService.actualizarSocio(1L, dto);

        assertEquals("Carlos", actualizado.getNombre());
        assertFalse(actualizado.isActivo());
    }

    @Test
    void borrarSocio_cuandoExiste_eliminaElRegistro() {
        when(repo.findById(1L)).thenReturn(Optional.of(socioBase));

        socioService.borrarSocio(1L);

        verify(repo).delete(socioBase);
    }
}
