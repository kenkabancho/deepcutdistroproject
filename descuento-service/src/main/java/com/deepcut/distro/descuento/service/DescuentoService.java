package com.deepcut.distro.descuento.service;

import com.deepcut.distro.descuento.dto.DescuentoRequest;
import com.deepcut.distro.descuento.exception.CodigoDuplicadoException;
import com.deepcut.distro.descuento.exception.DescuentoVencidoException;
import com.deepcut.distro.descuento.exception.ResourceNotFoundException;
import com.deepcut.distro.descuento.model.Descuento;
import com.deepcut.distro.descuento.repository.DescuentoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DescuentoService {

    private static final Logger log = LoggerFactory.getLogger(DescuentoService.class);

    private final DescuentoRepository repository;

    public DescuentoService(DescuentoRepository repository) {
        this.repository = repository;
    }

    public List<Descuento> listar() {
        return repository.findAll();
    }

    public Descuento buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Descuento no encontrado con id " + id));
    }

    public Descuento crear(DescuentoRequest request) {
        if (repository.existsByCodigo(request.getCodigo())) {
            throw new CodigoDuplicadoException("Ya existe un descuento con código " + request.getCodigo());
        }

        Descuento descuento = Descuento.builder()
                .codigo(request.getCodigo())
                .descripcion(request.getDescripcion())
                .porcentaje(request.getPorcentaje())
                .fechaInicio(request.getFechaInicio())
                .fechaTermino(request.getFechaTermino())
                .activo(true)
                .build();

        log.info("Creando descuento con código {}", request.getCodigo());
        return repository.save(descuento);
    }

    public Descuento actualizar(Long id, DescuentoRequest request) {
        Descuento descuento = buscarPorId(id);
        descuento.setDescripcion(request.getDescripcion());
        descuento.setPorcentaje(request.getPorcentaje());
        descuento.setFechaInicio(request.getFechaInicio());
        descuento.setFechaTermino(request.getFechaTermino());
        log.info("Actualizando descuento {}", id);
        return repository.save(descuento);
    }

    public Descuento validarPorCodigo(String codigo) {
        Descuento descuento = repository.findByCodigo(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un descuento con código " + codigo));

        LocalDateTime ahora = LocalDateTime.now();
        if (!descuento.isActivo() || ahora.isBefore(descuento.getFechaInicio()) || ahora.isAfter(descuento.getFechaTermino())) {
            log.warn("Descuento {} no vigente al validar", codigo);
            throw new DescuentoVencidoException("El descuento " + codigo + " no está vigente");
        }

        return descuento;
    }

    public void eliminar(Long id) {
        Descuento descuento = buscarPorId(id);
        repository.delete(descuento);
        log.info("Descuento {} eliminado", id);
    }
}