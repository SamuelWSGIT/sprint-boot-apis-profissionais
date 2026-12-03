package br.com.hermex.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentação navegável com esquema Bearer para testar rotas que exigem login. */
@Configuration
public class OpenApiConfig {
    @Bean OpenAPI hermexOpenApi(){return new OpenAPI().info(new Info().title("Hermex API").version("v1").description("Autenticação, catálogo de veículos e reservas.")).components(new Components().addSecuritySchemes("bearerAuth",new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));}
}
