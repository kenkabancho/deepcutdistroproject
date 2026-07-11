package com.deepcut.distro.producto.service;

import com.deepcut.distro.producto.dto.ViniloRequest;
import com.deepcut.distro.producto.exception.ResourceNotFoundException;
import com.deepcut.distro.producto.model.Vinilo;
import com.deepcut.distro.producto.repository.ViniloRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {
    @Mock
    private ViniloRepository repository;

    @InjectMocks
    private ViniloService service;

    @Test
    void buscarPorId_debeRetornarRegistroCuandoExiste() {
        Vinilo entidad = new Vinilo();
        entidad.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(entidad));

        Vinilo resultado = service.buscarPorId(1L);

        assertEquals(1L, resultado.getId());
        verify(repository).findById(1L);
    }

    @Test
    void buscarPorId_debeLanzarExcepcionCuandoNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void listar_debeRetornarTodosLosVinilos() {
        Vinilo v1 = new Vinilo();
        v1.setId(1L);
        Vinilo v2 = new Vinilo();
        v2.setId(2L);
        when(repository.findAll()).thenReturn(List.of(v1, v2));

        List<Vinilo> resultado = service.listar();

        assertEquals(2, resultado.size());
        verify(repository).findAll();
    }

    @Test
    void crear_debeGuardarViniloConDatosDelRequest() {
        ViniloRequest request = new ViniloRequest("Abbey Road", "Rock", 10, 25000);
        when(repository.save(any(Vinilo.class))).thenAnswer(inv -> inv.getArgument(0));

        Vinilo resultado = service.crear(request);

        assertEquals("Abbey Road", resultado.getNombre());
        assertEquals("Rock", resultado.getGenero());
        assertEquals(10, resultado.getStock());
        verify(repository).save(any(Vinilo.class));
    }

    @Test
    void actualizar_debeModificarViniloExistente() {
        Vinilo existente = new Vinilo();
        existente.setId(1L);
        existente.setNombre("Nombre Viejo");
        existente.setGenero("Pop");
        existente.setStock(5);
        existente.setPrecio(15000);

        ViniloRequest request = new ViniloRequest("Nombre Nuevo", "Jazz", 8, 20000);

        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any(Vinilo.class))).thenAnswer(inv -> inv.getArgument(0));

        Vinilo resultado = service.actualizar(1L, request);

        assertEquals("Nombre Nuevo", resultado.getNombre());
        assertEquals("Jazz", resultado.getGenero());
        assertEquals(8, resultado.getStock());
        verify(repository).save(any(Vinilo.class));
    }

    @Test
    void eliminar_debeBorrarViniloExistente() {
        Vinilo existente = new Vinilo();
        existente.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        service.eliminar(1L);

        verify(repository).delete(existente);
    }

    @Test
    void eliminar_debeLanzarExcepcionCuandoViniloNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.eliminar(99L));
    }
}