package org.chessclub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.chessclub.enums.UserRole;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Пользователь шахматного клуба")
public class ClubUserDto {

    @Schema(description = "ID (при создании не указывать)", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "Имя не может быть пустым")
    @Schema(description = "ФИО", example = "Анна Шахова")
    private String fullName;

    @NotBlank(message = "Email обязателен")
    @Email(message = "Некорректный email")
    @Schema(description = "Email (уникальный)", example = "anna@club.ru")
    private String email;

    @NotNull(message = "Роль обязательна")
    @Schema(description = "Роль", example = "MEMBER")
    private UserRole role;

    @Min(value = 0, message = "Рейтинг не может быть отрицательным")
    @Schema(description = "Рейтинг (для MEMBER)", example = "1500")
    private Integer rating;

    @Schema(description = "Активно ли членство", example = "true")
    private boolean active = true;

    @Schema(description = "Дата вступления", example = "2025-09-01")
    private LocalDate joinDate;
}
