package org.chessclub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.chessclub.dto.StandingsEntryDto;
import org.chessclub.dto.TournamentDto;
import org.chessclub.entity.TournamentEntity;
import org.chessclub.enums.TournamentStatus;
import org.chessclub.service.StandingsAsyncService;
import org.chessclub.service.TournamentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/tournaments")
@RequiredArgsConstructor
@Tag(name = "Турниры", description = "CRUD турниров, участники и турнирная таблица")
public class TournamentController {

    private final TournamentService tournamentService;
    private final StandingsAsyncService standingsAsyncService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Создать турнир")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Создан"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные")
    })
    public ResponseEntity<TournamentEntity> create(@Valid @RequestBody TournamentDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tournamentService.create(dto));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Список турниров", description = "Все турниры, либо фильтр по статусу и/или названию")
    public List<TournamentEntity> findAll(
            @Parameter(description = "Фильтр по статусу", example = "PLANNED")
            @RequestParam(required = false) TournamentStatus status,
            @Parameter(description = "Поиск по названию", example = "кубок")
            @RequestParam(required = false) String name) {
        if (status != null && name != null) {
            return tournamentService.findByStatus(status).stream()
                    .filter(t -> t.getName().toLowerCase().contains(name.toLowerCase()))
                    .toList();
        }
        if (status != null) {
            return tournamentService.findByStatus(status);
        }
        if (name != null) {
            return tournamentService.searchByName(name);
        }
        return tournamentService.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Турнир по id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Найден"),
            @ApiResponse(responseCode = "404", description = "Не найден")
    })
    public TournamentEntity findById(@PathVariable Long id) {
        return tournamentService.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Обновить турнир")
    public TournamentEntity update(@PathVariable Long id, @Valid @RequestBody TournamentDto dto) {
        return tournamentService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Удалить турнир")
    @ApiResponse(responseCode = "204", description = "Удалён")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tournamentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/participants/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Добавить участника в турнир")
    public TournamentEntity addParticipant(@PathVariable Long id, @PathVariable Long userId) {
        return tournamentService.addParticipant(id, userId);
    }

    @DeleteMapping("/{id}/participants/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Убрать участника из турнира")
    public TournamentEntity removeParticipant(@PathVariable Long id, @PathVariable Long userId) {
        return tournamentService.removeParticipant(id, userId);
    }

    @GetMapping("/{id}/standings")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Турнирная таблица (последовательно)")
    public List<StandingsEntryDto> standings(@PathVariable Long id) {
        return tournamentService.standings(id);
    }

    @GetMapping("/{id}/standings/parallel")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Турнирная таблица (многопоточно, @Async)",
            description = "Демонстрация многопоточной обработки лаб 2: расчёт в пуле standings-async-")
    public CompletableFuture<List<StandingsEntryDto>> standingsParallel(@PathVariable Long id) {
        return standingsAsyncService.standingsAsync(id);
    }
}
