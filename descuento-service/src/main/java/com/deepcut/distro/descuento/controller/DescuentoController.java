package com.deepcut.distro.descuento.controller;

import com.deepcut.distro.descuento.dto.DescuentoRequest;
import com.deepcut.distro.descuento.model.Descuento;
import com.deepcut.distro.descuento.service.DescuentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/descuentos")
public class DescuentoController {

    private final DescuentoService service;

    public DescuentoController(DescuentoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Descuento>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Descuento> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/validar/{codigo}")
    public ResponseEntity<Descuento> validarPorCodigo(@PathVariable String codigo) {
        return ResponseEntity.ok(service.validarPorCodigo(codigo));
    }

    @PostMapping
    public ResponseEntity<Descuento> crear(@Valid @RequestBody DescuentoRequest request) {
        Descuento creado = service.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Descuento> actualizar(@PathVariable Long id, @Valid @RequestBody DescuentoRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}