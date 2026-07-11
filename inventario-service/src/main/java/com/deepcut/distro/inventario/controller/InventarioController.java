package com.deepcut.distro.inventario.controller;

import com.deepcut.distro.inventario.dto.DescontarStockRequest;
import com.deepcut.distro.inventario.dto.InventarioRequest;
import com.deepcut.distro.inventario.model.Inventario;
import com.deepcut.distro.inventario.service.InventarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventarios")
public class InventarioController {

    private final InventarioService service;

    public InventarioController(InventarioService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Inventario>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Inventario> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/vinilo/{viniloId}")
    public ResponseEntity<List<Inventario>> buscarPorVinilo(@PathVariable Long viniloId) {
        return ResponseEntity.ok(service.buscarPorVinilo(viniloId));
    }

    @PostMapping
    public ResponseEntity<Inventario> crear(@Valid @RequestBody InventarioRequest request) {
        Inventario creado = service.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Inventario> actualizar(@PathVariable Long id, @Valid @RequestBody InventarioRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @PatchMapping("/{id}/descontar")
    public ResponseEntity<Inventario> descontarStock(@PathVariable Long id, @Valid @RequestBody DescontarStockRequest request) {
        return ResponseEntity.ok(service.descontarStock(id, request.getCantidad()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}