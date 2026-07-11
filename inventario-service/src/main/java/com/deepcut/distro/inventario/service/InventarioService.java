package com.deepcut.distro.inventario.service;

import com.deepcut.distro.inventario.dto.InventarioRequest;
import com.deepcut.distro.inventario.dto.ViniloResponse;
import com.deepcut.distro.inventario.exception.ResourceNotFoundException;
import com.deepcut.distro.inventario.exception.StockInsuficienteException;
import com.deepcut.distro.inventario.model.Inventario;
import com.deepcut.distro.inventario.repository.InventarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InventarioService {

    private static final Logger log = LoggerFactory.getLogger(InventarioService.class);

    private final InventarioRepository repository;
    private final WebClient.Builder webClientBuilder;

    @Value("${services.vinilo.url}")
    private String viniloServiceUrl;

    public InventarioService(InventarioRepository repository, WebClient.Builder webClientBuilder) {
        this.repository = repository;
        this.webClientBuilder = webClientBuilder;
    }

    public List<Inventario> listar() {
        return repository.findAll();
    }

    public Inventario buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventario no encontrado con id " + id));
    }

    public List<Inventario> buscarPorVinilo(Long viniloId) {
        return repository.findByViniloId(viniloId);
    }

    public Inventario crear(InventarioRequest request) {
        ViniloResponse vinilo = webClientBuilder.build()
                .get()
                .uri(viniloServiceUrl + "/api/vinilos/{id}", request.getViniloId())
                .retrieve()
                .bodyToMono(ViniloResponse.class)
                .onErrorResume(ex -> {
                    throw new ResourceNotFoundException("Vinilo no encontrado con id " + request.getViniloId());
                })
                .block();

        log.info("Creando inventario para vinilo {} ({}) en sucursal {}", vinilo.getId(), vinilo.getTitulo(), request.getSucursal());

        Inventario inventario = Inventario.builder()
                .viniloId(request.getViniloId())
                .sucursal(request.getSucursal())
                .cantidadDisponible(request.getCantidadDisponible())
                .stockMinimo(request.getStockMinimo())
                .fechaActualizacion(LocalDateTime.now())
                .build();

        return repository.save(inventario);
    }

    public Inventario actualizar(Long id, InventarioRequest request) {
        Inventario inventario = buscarPorId(id);
        inventario.setSucursal(request.getSucursal());
        inventario.setCantidadDisponible(request.getCantidadDisponible());
        inventario.setStockMinimo(request.getStockMinimo());
        inventario.setFechaActualizacion(LocalDateTime.now());
        log.info("Actualizando inventario {}", id);
        return repository.save(inventario);
    }

    public Inventario descontarStock(Long id, Integer cantidad) {
        Inventario inventario = buscarPorId(id);
        if (inventario.getCantidadDisponible() < cantidad) {
            log.warn("Stock insuficiente para inventario {}: disponible {}, solicitado {}", id, inventario.getCantidadDisponible(), cantidad);
            throw new StockInsuficienteException("Stock insuficiente en inventario " + id);
        }
        inventario.setCantidadDisponible(inventario.getCantidadDisponible() - cantidad);
        inventario.setFechaActualizacion(LocalDateTime.now());
        return repository.save(inventario);
    }

    public void eliminar(Long id) {
        Inventario inventario = buscarPorId(id);
        repository.delete(inventario);
        log.info("Inventario {} eliminado", id);
    }
}