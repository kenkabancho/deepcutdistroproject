CREATE TABLE notificacion (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              destinatario_id BIGINT NOT NULL,
                              tipo VARCHAR(20) NOT NULL,
                              referencia_id BIGINT NOT NULL,
                              mensaje VARCHAR(255) NOT NULL,
                              leida BOOLEAN NOT NULL DEFAULT FALSE,
                              fecha_creacion TIMESTAMP NOT NULL
);