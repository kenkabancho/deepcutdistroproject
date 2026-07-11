package com.deepcut.distro.pago.service;

import com.deepcut.distro.pago.dto.PagoRequest;
import com.deepcut.distro.pago.dto.PedidoResponse;
import com.deepcut.distro.pago.exception.ResourceNotFoundException;
import com.deepcut.distro.pago.model.Pago;
import com.deepcut.distro.pago.repository.PagoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings({"unchecked", "rawtypes"})
class PagoServiceTest {
    @Mock
    private PagoRepository repository;

    @Mock
    private WebClient.Builder webClientBuilder;

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private PagoService service;

    @Test
    void buscarPorId_debeRetornarRegistroCuandoExiste() {
        Pago entidad = new Pago();
        entidad.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(entidad));

        Pago resultado = service.buscarPorId(1L);

        assertEquals(1L, resultado.getId());
        verify(repository).findById(1L);
    }

    @Test
    void buscarPorId_debeLanzarExcepcionCuandoNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void listar_debeRetornarTodosLosPagos() {
        Pago p1 = new Pago();
        p1.setId(1L);
        Pago p2 = new Pago();
        p2.setId(2L);
        when(repository.findAll()).thenReturn(List.of(p1, p2));

        List<Pago> resultado = service.listar();

        assertEquals(2, resultado.size());
        verify(repository).findAll();
    }

    @Test
    void crear_debeCrearPagoAprobadoConsultandoElPedido() {
        PagoRequest request = new PagoRequest(1L, "TARJETA", 25000);
        PedidoResponse pedidoResponse = new PedidoResponse(1L, 10L, 20L, 2, 25000, "CREADO", LocalDateTime.now());

        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString(), any(Object.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(PedidoResponse.class)).thenReturn(Mono.just(pedidoResponse));
        when(repository.save(any(Pago.class))).thenAnswer(inv -> inv.getArgument(0));

        Pago resultado = service.crear(request);

        assertEquals(1L, resultado.getPedidoId());
        assertEquals("APROBADO", resultado.getEstado());
        assertEquals("TARJETA", resultado.getMetodo());
        verify(repository).save(any(Pago.class));
    }

    @Test
    void eliminar_debeBorrarPagoExistente() {
        Pago existente = new Pago();
        existente.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        service.eliminar(1L);

        verify(repository).delete(existente);
    }

    @Test
    void eliminar_debeLanzarExcepcionCuandoPagoNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.eliminar(99L));
    }
}