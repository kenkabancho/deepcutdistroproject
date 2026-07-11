package com.deepcut.distro.despacho.service;

import com.deepcut.distro.despacho.dto.DespachoRequest;
import com.deepcut.distro.despacho.dto.PedidoResponse;
import com.deepcut.distro.despacho.exception.ResourceNotFoundException;
import com.deepcut.distro.despacho.model.Despacho;
import com.deepcut.distro.despacho.repository.DespachoRepository;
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
class DespachoServiceTest {
    @Mock
    private DespachoRepository repository;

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
    private DespachoService service;

    @Test
    void buscarPorId_debeRetornarRegistroCuandoExiste() {
        Despacho entidad = new Despacho();
        entidad.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(entidad));

        Despacho resultado = service.buscarPorId(1L);

        assertEquals(1L, resultado.getId());
        verify(repository).findById(1L);
    }

    @Test
    void buscarPorId_debeLanzarExcepcionCuandoNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void listar_debeRetornarTodosLosDespachos() {
        Despacho d1 = new Despacho();
        d1.setId(1L);
        Despacho d2 = new Despacho();
        d2.setId(2L);
        when(repository.findAll()).thenReturn(List.of(d1, d2));

        List<Despacho> resultado = service.listar();

        assertEquals(2, resultado.size());
        verify(repository).findAll();
    }

    @Test
    void crear_debeProgramarDespachoConsultandoElPedido() {
        DespachoRequest request = new DespachoRequest(1L, "Av. Siempre Viva 123", "Santiago");
        PedidoResponse pedidoResponse = new PedidoResponse(1L, 10L, 20L, 2, 25000, "CREADO", LocalDateTime.now());

        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString(), any(Object.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(PedidoResponse.class)).thenReturn(Mono.just(pedidoResponse));
        when(repository.save(any(Despacho.class))).thenAnswer(inv -> inv.getArgument(0));

        Despacho resultado = service.crear(request);

        assertEquals(1L, resultado.getPedidoId());
        assertEquals("PROGRAMADO", resultado.getEstado());
        assertEquals("Santiago", resultado.getComuna());
        verify(repository).save(any(Despacho.class));
    }

    @Test
    void eliminar_debeBorrarDespachoExistente() {
        Despacho existente = new Despacho();
        existente.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        service.eliminar(1L);

        verify(repository).delete(existente);
    }

    @Test
    void eliminar_debeLanzarExcepcionCuandoDespachoNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.eliminar(99L));
    }
}