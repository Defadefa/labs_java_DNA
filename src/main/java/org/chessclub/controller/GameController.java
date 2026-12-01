package org.chessclub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.chessclub.dto.GameDto;
import org.chessclub.entity.GameEntity;
import org.chessclub.enums.GameResult;
import org.chessclub.service.GameService;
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

@RestController
@RequestMapping("/api/games")
@RequiredArgsConstructor
@Tag(name = "Партии", description = "CRUD партий и фильтры по турниру/результату")
public class GameController {

    private final GameService gameService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Создать партию")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Создана"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные (например, игрок сам с собой)")
    })
    public ResponseEntity<GameEntity> create(@Valid @RequestBody GameDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gameService.create(dto));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Список партий", description = "Все партии, либо фильтр по турниру и/или результату")
    public List<GameEntity> findAll(
            @Parameter(description = "Фильтр по турниру", example = "1")
            @RequestParam(required = false) Long tournamentId,
            @Parameter(description = "Фильтр по результату", example = "DRAW")
            @RequestParam(required = false) GameResult result) {
        if (tournamentId != null && result != null) {
            return gameService.findByTournament(tournamentId).stream()
                    .filter(g -> g.getResult() == result)
                    .toList();
        }
        if (tournamentId != null) {
            return gameService.findByTournament(tournamentId);
        }
        if (result != null) {
            return gameService.findByResult(result);
        }
        return gameService.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Партия по id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Найдена"),
            @ApiResponse(responseCode = "404", description = "Не найдена")
    })
    public GameEntity findById(@PathVariable Long id) {
        return gameService.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Обновить партию")
    public GameEntity update(@PathVariable Long id, @Valid @RequestBody GameDto dto) {
        return gameService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Удалить партию")
    @ApiResponse(responseCode = "204", description = "Удалена")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        gameService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
