package com.deepcut.distro.pedido.service;

import com.deepcut.distro.pedido.dto.ClienteResponse;
import com.deepcut.distro.pedido.dto.PedidoRequest;
import com.deepcut.distro.pedido.dto.ProductoResponse;
import com.deepcut.distro.pedido.exception.ResourceNotFoundException;
import com.deepcut.distro.pedido.model.Pedido;
import com.deepcut.distro.pedido.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PedidoService {
    private final PedidoRepository repository;
    private final WebClient.Builder webClientBuilder;

    @Value("${services.cliente.url:http://CLIENTE-SERVICE}")
    private String clienteServiceUrl;

    @Value("${services.vinilo.url:http://VINILO-SERVICE}")
    private String viniloServiceUrl;

    public List<Pedido> listar() { return repository.findAll(); }

    public Pedido buscarPorId(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe pedido con ID " + id));
    }

    public Pedido crear(PedidoRequest request) {
        ClienteResponse cliente = webClientBuilder.build().get()
                .uri(clienteServiceUrl + "/api/clientes/{id}", request.getClienteId())
                .retrieve().bodyToMono(ClienteResponse.class).block();

        ProductoResponse producto = webClientBuilder.build().get()
                .uri(viniloServiceUrl + "/api/vinilos/{id}", request.getViniloId())
                .retrieve().bodyToMono(ProductoResponse.class).block();

        int total = producto.precio() * request.getCantidad();
        Pedido pedido = Pedido.builder()
                .clienteId(cliente.id())
                .viniloId(producto.id())
                .cantidad(request.getCantidad())
                .totalEstimado(total)
                .estado("CREADO")
                .fechaCreacion(LocalDateTime.now())
                .build();
        log.info("Pedido creado para cliente {} y vinilo {}", cliente.nombre(), producto.nombre());
        return repository.save(pedido);
    }

    public void eliminar(Long id) { repository.delete(buscarPorId(id)); }
}
