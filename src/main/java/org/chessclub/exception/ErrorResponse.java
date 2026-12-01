package org.chessclub.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * Лаб 3: единый формат тела ошибки для REST API.
 * Возвращается из GlobalExceptionHandler, виден в Swagger.
 */
@Schema(description = "Описание ошибки REST API")
public class ErrorResponse {

    @Schema(description = "Время ошибки", example = "2026-12-01T18:00:00")
    private LocalDateTime timestamp;

    @Schema(description = "HTTP-статус", example = "404")
    private int status;

    @Schema(description = "Короткое название ошибки", example = "Not Found")
    private String error;

    @Schema(description = "Подробное описание ошибки", example = "Пользователь не найден: 99")
    private String message;

    @Schema(description = "Как исправить", example = "Проверьте id и повторите запрос GET /api/users")
    private String hint;

    @Schema(description = "Путь запроса", example = "/api/users/99")
    private String path;

    public ErrorResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public ErrorResponse(int status, String error, String message, String hint, String path) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.error = error;
        this.message = message;
        this.hint = hint;
        this.path = path;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getHint() {
        return hint;
    }

    public void setHint(String hint) {
        this.hint = hint;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }
}
