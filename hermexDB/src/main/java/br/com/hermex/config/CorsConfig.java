package br.com.hermex.config;

import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/** Permite chamadas somente das origens listadas em CORS_ALLOWED_ORIGINS. */
@Configuration
public class CorsConfig {
    @Bean CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.allowed-origins}") String allowed){
        var cors=new CorsConfiguration();cors.setAllowedOrigins(Arrays.stream(allowed.split(",")).map(String::trim).filter(s->!s.isBlank()).toList());
        cors.setAllowedMethods(java.util.List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
        cors.setAllowedHeaders(java.util.List.of("Authorization","Content-Type"));cors.setExposedHeaders(java.util.List.of("Location"));cors.setAllowCredentials(false);
        var source=new UrlBasedCorsConfigurationSource();source.registerCorsConfiguration("/api/**",cors);return source;
    }
}
