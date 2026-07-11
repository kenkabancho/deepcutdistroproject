package com.deepcut.distro.pago.repository;

import com.deepcut.distro.pago.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoRepository extends JpaRepository<Pago, Long> {
}
