package com.deepcut.distro.notificacion.repository;

import com.deepcut.distro.notificacion.model.Notificacion;
import com.deepcut.distro.notificacion.model.TipoNotificacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
    List<Notificacion> findByDestinatarioId(Long destinatarioId);
    Optional<Notificacion> findByDestinatarioIdAndTipoAndReferenciaId(Long destinatarioId, TipoNotificacion tipo, Long referenciaId);
}