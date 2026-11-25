package org.chessclub.service;

import org.chessclub.dto.TournamentDto;
import org.chessclub.entity.ClubUserEntity;
import org.chessclub.entity.TournamentEntity;
import org.chessclub.enums.TournamentStatus;
import org.chessclub.repository.jpa.ClubUserJpaRepository;
import org.chessclub.repository.jpa.TournamentJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest
class TournamentServiceTest {

    @Autowired
    private TournamentService tournamentService;

    @MockitoBean
    private TournamentJpaRepository tournamentRepository;

    @MockitoBean
    private ClubUserJpaRepository userRepository;

    private TournamentDto dto() {
        TournamentDto dto = new TournamentDto();
        dto.setName("Осенний кубок");
        dto.setDate(LocalDate.of(2026, 11, 20));
        dto.setStatus(TournamentStatus.PLANNED);
        dto.setParticipantIds(new HashSet<>());
        return dto;
    }

    @Test
    void createSavesTournament() {
        when(tournamentRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        TournamentEntity saved = tournamentService.create(dto());
        assertEquals("Осенний кубок", saved.getName());
    }

    @Test
    void createBlankNameThrows() {
        TournamentDto bad = dto();
        bad.setName(" ");
        assertThrows(IllegalArgumentException.class, () -> tournamentService.create(bad));
    }

    @Test
    void findByIdNotFoundThrows() {
        when(tournamentRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> tournamentService.findById(99L));
    }

    @Test
    void findByStatusDelegatesToRepository() {
        when(tournamentRepository.findByStatus(TournamentStatus.PLANNED)).thenReturn(List.of(new TournamentEntity()));
        assertEquals(1, tournamentService.findByStatus(TournamentStatus.PLANNED).size());
    }

    @Test
    void standingsEmptyWhenNoGames() {
        TournamentEntity t = new TournamentEntity();
        t.setId(1L);
        t.setName("Кубок");
        t.setStatus(TournamentStatus.PLANNED);
        ClubUserEntity anna = new ClubUserEntity();
        anna.setId(3L);
        anna.setFullName("Анна Шахова");
        anna.setRating(1500);
        t.getParticipants().add(anna);
        when(tournamentRepository.findById(1L)).thenReturn(Optional.of(t));
        assertEquals(1, tournamentService.standings(1L).size());
        assertEquals(0.0, tournamentService.standings(1L).get(0).getPoints());
    }
}
