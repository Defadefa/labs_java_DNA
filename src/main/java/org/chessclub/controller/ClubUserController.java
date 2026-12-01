package org.chessclub.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.chessclub.dto.ClubUserDto;
import org.chessclub.entity.ClubUserEntity;
import org.chessclub.enums.UserRole;
import org.chessclub.service.ClubUserService;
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
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Пользователи", description = "CRUD и фильтры пользователей клуба")
public class ClubUserController {

    private final ClubUserService userService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Создать пользователя", description = "Создаёт пользователя с ролью ADMIN/MANAGER/MEMBER")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Создан"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные (см. message и hint в теле ошибки)"),
            @ApiResponse(responseCode = "409", description = "Email уже занят"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public ResponseEntity<ClubUserEntity> create(
            @Valid @RequestBody ClubUserDto dto) {
        ClubUserEntity created = userService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Список пользователей", description = "Все пользователи, либо фильтр по роли и/или части имени")
    @ApiResponse(responseCode = "200", description = "OK")
    public List<ClubUserEntity> findAll(
            @Parameter(description = "Фильтр по роли", example = "MEMBER")
            @RequestParam(required = false) UserRole role,
            @Parameter(description = "Поиск по части имени", example = "шах")
            @RequestParam(required = false) String name) {
        if (role != null && name != null) {
            return userService.findByRole(role).stream()
                    .filter(u -> u.getFullName().toLowerCase().contains(name.toLowerCase()))
                    .toList();
        }
        if (role != null) {
            return userService.findByRole(role);
        }
        if (name != null) {
            return userService.searchByName(name);
        }
        return userService.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Найти пользователя по id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Найден"),
            @ApiResponse(responseCode = "404", description = "Не найден")
    })
    public ClubUserEntity findById(
            @Parameter(description = "ID пользователя", example = "3")
            @PathVariable Long id) {
        return userService.findById(id);
    }

    @GetMapping("/by-email")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Найти пользователя по email (фильтр)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Найден"),
            @ApiResponse(responseCode = "404", description = "Не найден")
    })
    public ClubUserEntity findByEmail(
            @Parameter(description = "Email", example = "anna@club.ru")
            @RequestParam String email) {
        return userService.findByEmail(email);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Обновить пользователя")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Обновлён"),
            @ApiResponse(responseCode = "400", description = "Некорректные данные (см. message и hint)"),
            @ApiResponse(responseCode = "404", description = "Не найден"),
            @ApiResponse(responseCode = "409", description = "Email уже занят"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public ClubUserEntity update(
            @PathVariable Long id,
            @Valid @RequestBody ClubUserDto dto) {
        return userService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Удалить пользователя")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Удалён"),
            @ApiResponse(responseCode = "404", description = "Не найден")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
