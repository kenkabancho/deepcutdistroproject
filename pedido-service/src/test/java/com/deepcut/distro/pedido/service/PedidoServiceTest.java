package com.deepcut.distro.pedido.service;

import com.deepcut.distro.pedido.dto.ClienteResponse;
import com.deepcut.distro.pedido.dto.PedidoRequest;
import com.deepcut.distro.pedido.dto.ProductoResponse;
import com.deepcut.distro.pedido.exception.ResourceNotFoundException;
import com.deepcut.distro.pedido.model.Pedido;
import com.deepcut.distro.pedido.repository.PedidoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings({"unchecked", "rawtypes"})
class PedidoServiceTest {
    @Mock
    private PedidoRepository repository;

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
    private PedidoService service;

    @Test
    void buscarPorId_debeRetornarRegistroCuandoExiste() {
        Pedido entidad = new Pedido();
        entidad.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(entidad));

        Pedido resultado = service.buscarPorId(1L);

        assertEquals(1L, resultado.getId());
        verify(repository).findById(1L);
    }

    @Test
    void buscarPorId_debeLanzarExcepcionCuandoNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void listar_debeRetornarTodosLosPedidos() {
        Pedido p1 = new Pedido();
        p1.setId(1L);
        Pedido p2 = new Pedido();
        p2.setId(2L);
        when(repository.findAll()).thenReturn(List.of(p1, p2));

        List<Pedido> resultado = service.listar();

        assertEquals(2, resultado.size());
        verify(repository).findAll();
    }

    @Test
    void crear_debeCalcularTotalConsultandoClienteYVinilo() {
        PedidoRequest request = new PedidoRequest(10L, 20L, 2);
        ClienteResponse cliente = new ClienteResponse(10L, "11111111-1", "Juan Pérez", "juan@correo.cl", "+56911111111");
        ProductoResponse producto = new ProductoResponse(20L, "Abbey Road", "Rock", 5, 15000);

        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString(), any(Object.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(ClienteResponse.class)).thenReturn(Mono.just(cliente));
        when(responseSpec.bodyToMono(ProductoResponse.class)).thenReturn(Mono.just(producto));
        when(repository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        Pedido resultado = service.crear(request);

        assertEquals(10L, resultado.getClienteId());
        assertEquals(20L, resultado.getViniloId());
        assertEquals(30000, resultado.getTotalEstimado()); // 15000 * 2
        assertEquals("CREADO", resultado.getEstado());
        verify(repository).save(any(Pedido.class));
    }

    @Test
    void eliminar_debeBorrarPedidoExistente() {
        Pedido existente = new Pedido();
        existente.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        service.eliminar(1L);

        verify(repository).delete(existente);
    }

    @Test
    void eliminar_debeLanzarExcepcionCuandoPedidoNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.eliminar(99L));
    }
}