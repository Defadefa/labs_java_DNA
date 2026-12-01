package org.chessclub.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.chessclub.exception.EmailAlreadyExistsException;
import org.chessclub.exception.GlobalExceptionHandler;
import org.chessclub.exception.InvalidDataException;
import org.chessclub.exception.ResourceNotFoundException;
import org.chessclub.service.ClubUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Лаб 3: тесты обработки исключений.
 * Проверяют, что каждое исключение даёт свой статус и подробное тело ошибки.
 * Реальную БД не трогают (сервис замокирован).
 */
@ExtendWith(MockitoExtension.class)
class ExceptionHandlerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Mock
    private ClubUserService userService;

    @BeforeEach
    void setup() {
        MappingJackson2HttpMessageConverter converter =
                new MappingJackson2HttpMessageConverter(objectMapper);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ClubUserController(userService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(converter)
                .build();
    }

    @Test
    void notFoundReturns404WithHint() throws Exception {
        when(userService.findById(99L))
                .thenThrow(new ResourceNotFoundException("Пользователь не найден: 99"));

        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Пользователь не найден: 99"))
                .andExpect(jsonPath("$.hint").exists())
                .andExpect(jsonPath("$.path").value("/api/users/99"));
    }

    @Test
    void duplicateEmailReturns409() throws Exception {
        when(userService.create(any()))
                .thenThrow(new EmailAlreadyExistsException("anna@club.ru"));

        mockMvc.perform(post("/api/users")
                        .contentType("application/json")
                        .content("{\"fullName\":\"Анна\",\"email\":\"anna@club.ru\",\"role\":\"MEMBER\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.hint").exists());
    }

    @Test
    void invalidDataReturns400() throws Exception {
        when(userService.create(any()))
                .thenThrow(new InvalidDataException("Рейтинг не может быть отрицательным"));

        mockMvc.perform(post("/api/users")
                        .contentType("application/json")
                        .content("{\"fullName\":\"Анна\",\"email\":\"anna@club.ru\",\"role\":\"MEMBER\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Рейтинг не может быть отрицательным"));
    }
}
