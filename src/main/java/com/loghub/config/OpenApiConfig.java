package com.loghub.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String API_KEY_SCHEME = "X-API-KEY";

    @Bean
    public OpenAPI logHubOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LogHub API")
                        .description("""
                            **LogHub** es un sistema centralizado de monitoreo de logs para arquitecturas
                            de microservicios y sistemas distribuidos.
                            
                            ## Autenticación
                            El endpoint de registro de logs (`POST /api/logs`) requiere una **API Key**
                            enviada en la cabecera HTTP `X-API-KEY`. Esta clave se obtiene al registrar
                            una aplicación en el sistema.
                            """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("LogHub Team")
                                .email("admin@loghub.api"))
                        .license(new License()
                                .name("MIT License")))

                // Definir el esquema de seguridad (API Key en header)
                .components(new Components()
                        .addSecuritySchemes(API_KEY_SCHEME, new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name(API_KEY_SCHEME)
                                .description("API Key obtenida al registrar la aplicación en LogHub.")))

                // Aplicar seguridad globalmente (se puede sobrescribir por endpoint)
                .addSecurityItem(new SecurityRequirement().addList(API_KEY_SCHEME));
    }
}
