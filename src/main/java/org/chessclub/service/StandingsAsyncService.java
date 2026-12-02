package org.chessclub.service;

import lombok.RequiredArgsConstructor;
import org.chessclub.dto.StandingsEntryDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class StandingsAsyncService {

    private static final Logger log = LoggerFactory.getLogger(StandingsAsyncService.class);

    private final TournamentService tournamentService;

    @Async("standingsExecutor")
    public CompletableFuture<List<StandingsEntryDto>> standingsAsync(Long tournamentId) {
        log.info("Поток {} начал параллельный расчёт таблицы турнира {}",
                Thread.currentThread().getName(), tournamentId);
        List<StandingsEntryDto> rows = tournamentService.standings(tournamentId).stream()
                .parallel()
                .peek(e -> log.info("Поток {} обработал игрока {}",
                        Thread.currentThread().getName(), e.getFullName()))
                .toList();
        log.info("Поток {} завершил расчёт турнира {}",
                Thread.currentThread().getName(), tournamentId);
        return CompletableFuture.completedFuture(rows);
    }
}
