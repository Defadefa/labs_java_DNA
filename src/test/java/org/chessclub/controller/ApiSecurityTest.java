package org.chessclub.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Лаб 4: проверка Spring Security.
 * Без логина — 401, MEMBER читает но не удаляет (403),
 * MANAGER создаёт (201), ADMIN удаляет (проходит security, сервис отвечает 404).
 * Реальную PostgreSQL не трогаем — работает H2 из src/test.
 */
@SpringBootTest
class ApiSecurityTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void unauthenticatedGetReturns401() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void memberCanReadButCannotDelete() throws Exception {
        mockMvc.perform(get("/api/users").with(httpBasic("member", "member123")))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/users/1").with(httpBasic("member", "member123")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void managerCanCreateButCannotDelete() throws Exception {
        String body = "{\"fullName\":\"Охранник Тестовый\",\"email\":\"guard@club.ru\","
                + "\"role\":\"MEMBER\",\"rating\":1200,\"active\":true}";

        mockMvc.perform(post("/api/users").with(httpBasic("manager", "manager123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/users/1").with(httpBasic("manager", "manager123")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanDelete() throws Exception {
        mockMvc.perform(delete("/api/users/999999").with(httpBasic("admin", "admin123")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
