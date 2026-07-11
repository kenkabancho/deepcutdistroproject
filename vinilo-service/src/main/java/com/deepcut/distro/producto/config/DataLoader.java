package com.deepcut.distro.producto.config;

import com.deepcut.distro.producto.model.Vinilo;
import com.deepcut.distro.producto.repository.ViniloRepository;
import net.datafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataLoader {
    @Bean
    CommandLineRunner cargarDatos(ViniloRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(Vinilo.builder()
                        .nombre("Hirohito y sus cumbias picaronas")
                        .genero("Cumbia")
                        .stock(20)
                        .precio(350000)
                        .build());

                Faker faker = new Faker();
                for (int i = 0; i < 4; i++) {
                    repository.save(Vinilo.builder()
                            .nombre(faker.commerce().productName())
                            .genero(faker.commerce().department())
                            .stock(faker.number().numberBetween(10, 100))
                            .precio(faker.number().numberBetween(5000, 90000))
                            .build());
                }
            }
        };
    }
}
