package org.chessclub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.chessclub.enums.TournamentStatus;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Турнир шахматного клуба")
public class TournamentDto {

    @Schema(description = "ID (при создании не указывать)", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "Название турнира не может быть пустым")
    @Schema(description = "Название", example = "Осенний кубок")
    private String name;

    @Schema(description = "Дата проведения", example = "2026-11-20")
    private LocalDate date;

    @NotNull(message = "Статус обязателен")
    @Schema(description = "Статус", example = "PLANNED")
    private TournamentStatus status = TournamentStatus.PLANNED;

    @Schema(description = "ID участников (должны существовать в /api/users)")
    private Set<Long> participantIds = new HashSet<>();
}
