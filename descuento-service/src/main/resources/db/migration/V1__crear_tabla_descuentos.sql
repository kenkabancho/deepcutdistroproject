CREATE TABLE descuento (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           codigo VARCHAR(30) NOT NULL UNIQUE,
                           descripcion VARCHAR(255) NOT NULL,
                           porcentaje INT NOT NULL,
                           fecha_inicio TIMESTAMP NOT NULL,
                           fecha_termino TIMESTAMP NOT NULL,
                           activo BOOLEAN NOT NULL DEFAULT TRUE
);