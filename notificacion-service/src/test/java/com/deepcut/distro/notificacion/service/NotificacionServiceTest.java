package com.deepcut.distro.notificacion.service;

import com.deepcut.distro.notificacion.exception.NotificacionDuplicadaException;
import com.deepcut.distro.notificacion.exception.ResourceNotFoundException;
import com.deepcut.distro.notificacion.model.Notificacion;
import com.deepcut.distro.notificacion.model.TipoNotificacion;
import com.deepcut.distro.notificacion.repository.NotificacionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.List;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificacionServiceTest {

    @Mock
    private NotificacionRepository repository;

    @Mock
    private WebClient.Builder webClientBuilder;

    @InjectMocks
    private NotificacionService service;

    @Test
    void buscarPorId_debeRetornarNotificacionCuandoExiste() {
        Notificacion entidad = Notificacion.builder().id(1L).destinatarioId(5L)
                .tipo(TipoNotificacion.DESPACHO).referenciaId(20L).mensaje("Tu pedido fue despachado")
                .leida(false).fechaCreacion(LocalDateTime.now()).build();
        when(repository.findById(1L)).thenReturn(Optional.of(entidad));

        Notificacion resultado = service.buscarPorId(1L);

        assertEquals(1L, resultado.getId());
        verify(repository).findById(1L);
    }

    @Test
    void buscarPorId_debeLanzarExcepcionCuandoNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void marcarComoLeida_debeActualizarEstado() {
        Notificacion entidad = Notificacion.builder().id(1L).destinatarioId(5L)
                .tipo(TipoNotificacion.DESPACHO).referenciaId(20L).mensaje("Tu pedido fue despachado")
                .leida(false).fechaCreacion(LocalDateTime.now()).build();
        when(repository.findById(1L)).thenReturn(Optional.of(entidad));
        when(repository.save(any(Notificacion.class))).thenAnswer(inv -> inv.getArgument(0));

        Notificacion resultado = service.marcarComoLeida(1L);

        assertTrue(resultado.isLeida());
    }

    @Test
    void eliminar_debeBorrarNotificacionExistente() {
        Notificacion entidad = Notificacion.builder().id(1L).destinatarioId(5L)
                .tipo(TipoNotificacion.DESPACHO).referenciaId(20L).mensaje("Tu pedido fue despachado")
                .leida(false).fechaCreacion(LocalDateTime.now()).build();
        when(repository.findById(1L)).thenReturn(Optional.of(entidad));

        service.eliminar(1L);

        verify(repository).delete(entidad);
    }

    @Test
    void buscarPorDestinatario_debeRetornarListaDeNotificaciones() {
        Notificacion entidad = Notificacion.builder().id(1L).destinatarioId(5L)
                .tipo(TipoNotificacion.PAGO).referenciaId(30L).mensaje("Tu pago fue aprobado")
                .leida(false).fechaCreacion(LocalDateTime.now()).build();
        when(repository.findByDestinatarioId(5L)).thenReturn(List.of(entidad));

        var resultado = service.buscarPorDestinatario(5L);

        assertEquals(1, resultado.size());
        verify(repository).findByDestinatarioId(5L);
    }
}