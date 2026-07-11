CREATE TABLE inventario (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            vinilo_id BIGINT NOT NULL,
                            sucursal VARCHAR(80) NOT NULL,
                            cantidad_disponible INT NOT NULL,
                            stock_minimo INT NOT NULL DEFAULT 0,
                            fecha_actualizacion TIMESTAMP NOT NULL
);