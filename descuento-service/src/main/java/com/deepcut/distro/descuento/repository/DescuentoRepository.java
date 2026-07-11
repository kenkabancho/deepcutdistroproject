package com.deepcut.distro.descuento.repository;

import com.deepcut.distro.descuento.model.Descuento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DescuentoRepository extends JpaRepository<Descuento, Long> {
    Optional<Descuento> findByCodigo(String codigo);
    boolean existsByCodigo(String codigo);
}