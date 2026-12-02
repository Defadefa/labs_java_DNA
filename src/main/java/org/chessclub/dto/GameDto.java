package org.chessclub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.chessclub.enums.GameResult;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Партия турнира")
public class GameDto {

    @Schema(description = "ID (при создании не указывать)", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotNull(message = "Белые обязательны")
    @Schema(description = "ID белых", example = "3")
    private Long whiteId;

    @NotNull(message = "Чёрные обязательны")
    @Schema(description = "ID чёрных", example = "4")
    private Long blackId;

    @NotNull(message = "Турнир обязателен")
    @Schema(description = "ID турнира", example = "1")
    private Long tournamentId;

    @NotNull(message = "Результат обязателен")
    @Schema(description = "Результат", example = "WHITE_WIN")
    private GameResult result;

    @Schema(description = "Дата партии", example = "2026-11-21")
    private LocalDate date;
}
