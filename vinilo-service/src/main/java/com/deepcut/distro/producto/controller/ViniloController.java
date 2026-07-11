package com.deepcut.distro.producto.controller;

import com.deepcut.distro.producto.dto.ViniloRequest;
import com.deepcut.distro.producto.model.Vinilo;
import com.deepcut.distro.producto.service.ViniloService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/vinilos")
@RequiredArgsConstructor
public class ViniloController {
    private final ViniloService service;

    @GetMapping("/")
    public CollectionModel<EntityModel<Vinilo>>listar() {
        List<EntityModel<Vinilo>> recursos = service.listar().stream().map(this::toModel).toList();
        return CollectionModel.of(recursos, linkTo(methodOn(ViniloController.class).listar()).withSelfRel());
    }

    @GetMapping("/{id}")
    public EntityModel<Vinilo> buscar(@PathVariable Long id) {
        return toModel(service.buscarPorId(id));
    }

    @PostMapping("/")
    public ResponseEntity<EntityModel<Vinilo>> crear(@Valid @RequestBody ViniloRequest request) {
        Vinilo creado = service.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toModel(creado));
    }


    @PutMapping("/{id}")
    public EntityModel<Vinilo> actualizar(@PathVariable Long id, @Valid @RequestBody ViniloRequest request) {
        return toModel(service.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private EntityModel<Vinilo> toModel(Vinilo entidad) {
        return EntityModel.of(entidad,
                linkTo(methodOn(ViniloController.class).buscar(entidad.getId())).withSelfRel(),
                linkTo(methodOn(ViniloController.class).listar()).withRel("todos"));
    }
}
