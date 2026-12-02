package org.chessclub.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI chessClubOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Шахматный клуб — Лаб 2")
                        .version("1.0.0")
                        .description("REST API шахматного клуба: пользователи, турниры, партии. "
                                + "Лаб 1 (in-memory модель) не изменена, лаб 2 добавляет PostgreSQL + JPA + Swagger.")
                        .contact(new Contact()
                                .name("Немущев Дмитрий Алексеевич")
                                .email("student@nstu.ru")));
    }
}
