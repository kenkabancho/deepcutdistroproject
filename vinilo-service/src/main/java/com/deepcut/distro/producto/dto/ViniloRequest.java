package com.deepcut.distro.producto.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ViniloRequest {
    @NotBlank(message = "El nombre del vinilo es obligatorio") private String nombre;
    @NotBlank(message = "El genero es obligatorio") private String genero;
    @Min(value = 0, message = "El stock no puede ser negativo") private Integer stock;
    @Min(value = 1, message = "El precio debe ser mayor a cero") private Integer precio;
}
