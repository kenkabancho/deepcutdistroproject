package com.deepcut.distro.cliente.repository;

import com.deepcut.distro.cliente.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}
