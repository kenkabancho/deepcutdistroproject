package com.deepcut.distro.producto.service;

import com.deepcut.distro.producto.dto.ViniloRequest;
import com.deepcut.distro.producto.exception.ResourceNotFoundException;
import com.deepcut.distro.producto.model.Vinilo;
import com.deepcut.distro.producto.repository.ViniloRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ViniloService {
    private final ViniloRepository repository;

    public List<Vinilo> listar() {
        log.info("Listando discos");
        return repository.findAll();
    }

    public Vinilo buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe producto con ID " + id));
    }

    public Vinilo crear(ViniloRequest request) {
        Vinilo entidad = new Vinilo();
        entidad.setNombre(request.getNombre());
        entidad.setGenero(request.getGenero());
        entidad.setStock(request.getStock());
        entidad.setPrecio(request.getPrecio());
        log.info("Creando vinilo: {}", request);
        return repository.save(entidad);
    }

    public Vinilo actualizar(Long id, ViniloRequest request) {
        Vinilo entidad = buscarPorId(id);
        entidad.setNombre(request.getNombre());
        entidad.setGenero(request.getGenero());
        entidad.setStock(request.getStock());
        entidad.setPrecio(request.getPrecio());
        log.info("Actualizando vinilo ID {}", id);
        return repository.save(entidad);
    }

    public void eliminar(Long id) {
        Vinilo entidad = buscarPorId(id);
        repository.delete(entidad);
        log.info("Eliminado vinilo ID {}", id);
    }
}
