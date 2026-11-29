package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI autoLocOpenApi() {
        return new OpenAPI().info(new Info().title("AutoLoc API").version("1.0")
                .description("Ateliers 1 a 5 : agences, vehicules, clients, reservations, contrats et paiements."));
    }
}
