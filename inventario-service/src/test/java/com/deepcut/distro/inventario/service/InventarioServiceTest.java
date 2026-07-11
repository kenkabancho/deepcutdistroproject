package com.deepcut.distro.inventario.service;

import com.deepcut.distro.inventario.exception.ResourceNotFoundException;
import com.deepcut.distro.inventario.exception.StockInsuficienteException;
import com.deepcut.distro.inventario.model.Inventario;
import com.deepcut.distro.inventario.repository.InventarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventarioServiceTest {

    @Mock
    private InventarioRepository repository;

    @Mock
    private WebClient.Builder webClientBuilder;

    @InjectMocks
    private InventarioService service;

    @Test
    void buscarPorId_debeRetornarInventarioCuandoExiste() {
        Inventario entidad = Inventario.builder().id(1L).viniloId(10L).sucursal("Central")
                .cantidadDisponible(5).stockMinimo(1).fechaActualizacion(LocalDateTime.now()).build();
        when(repository.findById(1L)).thenReturn(Optional.of(entidad));

        Inventario resultado = service.buscarPorId(1L);

        assertEquals(1L, resultado.getId());
        verify(repository).findById(1L);
    }

    @Test
    void buscarPorId_debeLanzarExcepcionCuandoNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void descontarStock_debeReducirCantidadDisponible() {
        Inventario entidad = Inventario.builder().id(1L).viniloId(10L).sucursal("Central")
                .cantidadDisponible(5).stockMinimo(1).fechaActualizacion(LocalDateTime.now()).build();
        when(repository.findById(1L)).thenReturn(Optional.of(entidad));
        when(repository.save(any(Inventario.class))).thenAnswer(inv -> inv.getArgument(0));

        Inventario resultado = service.descontarStock(1L, 3);

        assertEquals(2, resultado.getCantidadDisponible());
    }

    @Test
    void descontarStock_debeLanzarExcepcionCuandoNoHayStockSuficiente() {
        Inventario entidad = Inventario.builder().id(1L).viniloId(10L).sucursal("Central")
                .cantidadDisponible(2).stockMinimo(1).fechaActualizacion(LocalDateTime.now()).build();
        when(repository.findById(1L)).thenReturn(Optional.of(entidad));

        assertThrows(StockInsuficienteException.class, () -> service.descontarStock(1L, 5));
    }

    @Test
    void eliminar_debeBorrarInventarioExistente() {
        Inventario entidad = Inventario.builder().id(1L).viniloId(10L).sucursal("Central")
                .cantidadDisponible(5).stockMinimo(1).fechaActualizacion(LocalDateTime.now()).build();
        when(repository.findById(1L)).thenReturn(Optional.of(entidad));

        service.eliminar(1L);

        verify(repository).delete(entidad);
    }
}