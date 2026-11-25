package org.chessclub.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.chessclub.dto.ClubUserDto;
import org.chessclub.entity.ClubUserEntity;
import org.chessclub.enums.UserRole;
import org.chessclub.service.ClubUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ClubUserControllerTest {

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
                .setMessageConverters(converter)
                .build();
    }

    private ClubUserEntity entity() {
        ClubUserEntity e = new ClubUserEntity();
        e.setId(3L);
        e.setFullName("Анна Шахова");
        e.setEmail("anna@club.ru");
        e.setRole(UserRole.MEMBER);
        e.setRating(1500);
        e.setActive(true);
        e.setJoinDate(LocalDate.of(2025, 9, 1));
        return e;
    }

    @Test
    void createReturns201() throws Exception {
        when(userService.create(any())).thenReturn(entity());
        ClubUserDto dto = new ClubUserDto(null, "Анна Шахова", "anna@club.ru",
                UserRole.MEMBER, 1500, true, LocalDate.of(2025, 9, 1));
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("anna@club.ru"));
    }

    @Test
    void findAllReturnsList() throws Exception {
        when(userService.findAll()).thenReturn(List.of(entity()));
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fullName").value("Анна Шахова"));
    }

    @Test
    void findByIdReturnsOne() throws Exception {
        when(userService.findById(3L)).thenReturn(entity());
        mockMvc.perform(get("/api/users/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3));
    }

    @Test
    void updateReturnsUpdated() throws Exception {
        when(userService.update(eq(3L), any())).thenReturn(entity());
        ClubUserDto dto = new ClubUserDto(null, "Анна Шахова", "anna@club.ru",
                UserRole.MEMBER, 1600, true, LocalDate.of(2025, 9, 1));
        mockMvc.perform(put("/api/users/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/api/users/3")).andExpect(status().isNoContent());
    }
}
