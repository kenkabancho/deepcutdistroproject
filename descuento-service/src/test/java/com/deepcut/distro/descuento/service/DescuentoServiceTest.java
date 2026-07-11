package com.deepcut.distro.descuento.service;

import com.deepcut.distro.descuento.dto.DescuentoRequest;
import com.deepcut.distro.descuento.exception.CodigoDuplicadoException;
import com.deepcut.distro.descuento.exception.DescuentoVencidoException;
import com.deepcut.distro.descuento.exception.ResourceNotFoundException;
import com.deepcut.distro.descuento.model.Descuento;
import com.deepcut.distro.descuento.repository.DescuentoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DescuentoServiceTest {

    @Mock
    private DescuentoRepository repository;

    @InjectMocks
    private DescuentoService service;

    @Test
    void buscarPorId_debeRetornarDescuentoCuandoExiste() {
        Descuento entidad = Descuento.builder().id(1L).codigo("VERANO10").descripcion("Descuento de verano")
                .porcentaje(10).fechaInicio(LocalDateTime.now().minusDays(1))
                .fechaTermino(LocalDateTime.now().plusDays(5)).activo(true).build();
        when(repository.findById(1L)).thenReturn(Optional.of(entidad));

        Descuento resultado = service.buscarPorId(1L);

        assertEquals("VERANO10", resultado.getCodigo());
    }

    @Test
    void buscarPorId_debeLanzarExcepcionCuandoNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void crear_debeLanzarExcepcionCuandoCodigoYaExiste() {
        DescuentoRequest request = new DescuentoRequest();
        request.setCodigo("VERANO10");
        when(repository.existsByCodigo("VERANO10")).thenReturn(true);

        assertThrows(CodigoDuplicadoException.class, () -> service.crear(request));
    }

    @Test
    void validarPorCodigo_debeLanzarExcepcionCuandoEstaVencido() {
        Descuento vencido = Descuento.builder().id(1L).codigo("INVIERNO5").descripcion("Vencido")
                .porcentaje(5).fechaInicio(LocalDateTime.now().minusDays(10))
                .fechaTermino(LocalDateTime.now().minusDays(1)).activo(true).build();
        when(repository.findByCodigo("INVIERNO5")).thenReturn(Optional.of(vencido));

        assertThrows(DescuentoVencidoException.class, () -> service.validarPorCodigo("INVIERNO5"));
    }

    @Test
    void eliminar_debeBorrarDescuentoExistente() {
        Descuento entidad = Descuento.builder().id(1L).codigo("VERANO10").descripcion("Descuento de verano")
                .porcentaje(10).fechaInicio(LocalDateTime.now().minusDays(1))
                .fechaTermino(LocalDateTime.now().plusDays(5)).activo(true).build();
        when(repository.findById(1L)).thenReturn(Optional.of(entidad));

        service.eliminar(1L);

        verify(repository).delete(entidad);
    }
}