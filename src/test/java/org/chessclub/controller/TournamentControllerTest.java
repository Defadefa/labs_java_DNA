package org.chessclub.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.chessclub.dto.TournamentDto;
import org.chessclub.entity.TournamentEntity;
import org.chessclub.enums.TournamentStatus;
import org.chessclub.service.StandingsAsyncService;
import org.chessclub.service.TournamentService;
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
import java.util.HashSet;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TournamentControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Mock
    private TournamentService tournamentService;

    @Mock
    private StandingsAsyncService standingsAsyncService;

    @BeforeEach
    void setup() {
        MappingJackson2HttpMessageConverter converter =
                new MappingJackson2HttpMessageConverter(objectMapper);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new TournamentController(tournamentService, standingsAsyncService))
                .setMessageConverters(converter)
                .build();
    }

    private TournamentEntity entity() {
        TournamentEntity e = new TournamentEntity();
        e.setId(1L);
        e.setName("Осенний кубок");
        e.setDate(LocalDate.of(2026, 11, 20));
        e.setStatus(TournamentStatus.PLANNED);
        return e;
    }

    @Test
    void createReturns201() throws Exception {
        when(tournamentService.create(any())).thenReturn(entity());
        TournamentDto dto = new TournamentDto(null, "Осенний кубок",
                LocalDate.of(2026, 11, 20), TournamentStatus.PLANNED, new HashSet<>());
        mockMvc.perform(post("/api/tournaments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Осенний кубок"));
    }

    @Test
    void findAllReturnsList() throws Exception {
        when(tournamentService.findAll()).thenReturn(List.of(entity()));
        mockMvc.perform(get("/api/tournaments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Осенний кубок"));
    }

    @Test
    void findAllByStatusFilter() throws Exception {
        when(tournamentService.findByStatus(TournamentStatus.PLANNED)).thenReturn(List.of(entity()));
        mockMvc.perform(get("/api/tournaments").param("status", "PLANNED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("PLANNED"));
    }
}
