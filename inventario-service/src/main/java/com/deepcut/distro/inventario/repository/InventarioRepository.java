package com.deepcut.distro.inventario.repository;

import com.deepcut.distro.inventario.model.Inventario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventarioRepository extends JpaRepository<Inventario, Long> {
    List<Inventario> findByViniloId(Long viniloId);
    Optional<Inventario> findByViniloIdAndSucursal(Long viniloId, String sucursal);
}