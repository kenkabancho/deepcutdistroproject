package com.deepcut.distro.notificacion.service;

import com.deepcut.distro.notificacion.dto.NotificacionRequest;
import com.deepcut.distro.notificacion.dto.PedidoResponse;
import com.deepcut.distro.notificacion.exception.NotificacionDuplicadaException;
import com.deepcut.distro.notificacion.exception.ResourceNotFoundException;
import com.deepcut.distro.notificacion.model.Notificacion;
import com.deepcut.distro.notificacion.model.TipoNotificacion;
import com.deepcut.distro.notificacion.repository.NotificacionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionService.class);

    private final NotificacionRepository repository;
    private final WebClient.Builder webClientBuilder;

    @Value("${services.pedido.url}")
    private String pedidoServiceUrl;

    public NotificacionService(NotificacionRepository repository, WebClient.Builder webClientBuilder) {
        this.repository = repository;
        this.webClientBuilder = webClientBuilder;
    }

    public List<Notificacion> listar() {
        return repository.findAll();
    }

    public Notificacion buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notificación no encontrada con id " + id));
    }

    public List<Notificacion> buscarPorDestinatario(Long destinatarioId) {
        return repository.findByDestinatarioId(destinatarioId);
    }

    public Notificacion crear(NotificacionRequest request) {
        repository.findByDestinatarioIdAndTipoAndReferenciaId(
                        request.getDestinatarioId(), request.getTipo(), request.getReferenciaId())
                .ifPresent(n -> {
                    throw new NotificacionDuplicadaException(
                            "Ya existe una notificación de tipo " + request.getTipo() + " para esa referencia");
                });

        // Si es de tipo PEDIDO, valida contra pedido-service que el pedido exista
        if (request.getTipo() == TipoNotificacion.PEDIDO) {
            PedidoResponse pedido = webClientBuilder.build()
                    .get()
                    .uri(pedidoServiceUrl + "/api/pedidos/{id}", request.getReferenciaId())
                    .retrieve()
                    .bodyToMono(PedidoResponse.class)
                    .onErrorResume(ex -> {
                        throw new ResourceNotFoundException("Pedido no encontrado con id " + request.getReferenciaId());
                    })
                    .block();
            log.info("Pedido {} validado con estado {} para notificación", pedido.getId(), pedido.getEstado());
        }

        Notificacion notificacion = Notificacion.builder()
                .destinatarioId(request.getDestinatarioId())
                .tipo(request.getTipo())
                .referenciaId(request.getReferenciaId())
                .mensaje(request.getMensaje())
                .leida(false)
                .fechaCreacion(LocalDateTime.now())
                .build();

        log.info("Creando notificación tipo {} para destinatario {}", request.getTipo(), request.getDestinatarioId());
        return repository.save(notificacion);
    }

    public Notificacion marcarComoLeida(Long id) {
        Notificacion notificacion = buscarPorId(id);
        notificacion.setLeida(true);
        log.info("Notificación {} marcada como leída", id);
        return repository.save(notificacion);
    }

    public void eliminar(Long id) {
        Notificacion notificacion = buscarPorId(id);
        repository.delete(notificacion);
        log.info("Notificación {} eliminada", id);
    }
}