package org.chessclub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Строка турнирной таблицы")
public class StandingsEntryDto {

    @Schema(description = "ID игрока", example = "3")
    private Long userId;

    @Schema(description = "ФИО", example = "Анна Шахова")
    private String fullName;

    @Schema(description = "Очки", example = "2.5")
    private double points;

    @Schema(description = "Рейтинг", example = "1500")
    private Integer rating;
}
