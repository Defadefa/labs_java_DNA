package org.chessclub.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI chessClubOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Шахматный клуб — Лаб 4")
                        .version("1.0.0")
                        .description("REST API шахматного клуба: пользователи, турниры, партии. "
                                + "Лаб 4 добавляет Spring Security (роли ADMIN/MANAGER/MEMBER) и логирование в файл.")
                        .contact(new Contact()
                                .name("Немущев Дмитрий Алексеевич")
                                .email("student@nstu.ru")))
                .addSecurityItem(new SecurityRequirement().addList("basicAuth"))
                .components(new Components()
                        .addSecuritySchemes("basicAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic")));
    }
}
