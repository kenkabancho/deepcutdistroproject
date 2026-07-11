package com.deepcut.distro.notificacion.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI apiInfo() {
        return new OpenAPI().info(new Info()
                .title("Notificacion Service")
                .version("1.0.0")
                .description("Microservicio de notificaciones de pedidos, pagos y despachos."));
    }
}