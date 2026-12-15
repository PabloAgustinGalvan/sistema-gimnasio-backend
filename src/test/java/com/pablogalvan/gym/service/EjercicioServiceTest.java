package com.pablogalvan.gym.service;

import com.pablogalvan.gym.model.Ejercicio;
import com.pablogalvan.gym.repository.EjercicioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EjercicioServiceTest {

    @Mock
    private EjercicioRepository repo;

    @InjectMocks
    private EjercicioService ejercicioService;

    @Test
    void listar_devuelveCatalogoDeEjercicios() {
        Ejercicio e1 = new Ejercicio("Peso Muerto");
        when(repo.findAll()).thenReturn(List.of(e1));

        List<Ejercicio> resultado = ejercicioService.listar();

        assertEquals(1, resultado.size());
        assertEquals("Peso Muerto", resultado.get(0).getNombre());
        verify(repo).findAll();
    }

    @Test
    void guardar_persisteNuevoEjercicio() {
        Ejercicio dominadas = new Ejercicio("Dominadas");
        when(repo.save(dominadas)).thenReturn(dominadas);

        Ejercicio guardado = ejercicioService.guardar(dominadas);

        assertEquals("Dominadas", guardado.getNombre());
        verify(repo).save(dominadas);
    }
}
