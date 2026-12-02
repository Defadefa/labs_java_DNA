package org.chessclub.service;

import org.chessclub.dto.ClubUserDto;
import org.chessclub.entity.ClubUserEntity;
import org.chessclub.enums.UserRole;
import org.chessclub.repository.jpa.ClubUserJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
class ClubUserServiceTest {

    @Autowired
    private ClubUserService userService;

    @MockitoBean
    private ClubUserJpaRepository userRepository;

    private ClubUserDto dto() {
        return new ClubUserDto(null, "Анна Шахова", "anna@club.ru",
                UserRole.MEMBER, 1500, true, LocalDate.of(2025, 9, 1));
    }

    @Test
    void createSavesUser() {
        when(userRepository.findByEmail("anna@club.ru")).thenReturn(Optional.empty());
        when(userRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        ClubUserEntity saved = userService.create(dto());

        assertEquals("Анна Шахова", saved.getFullName());
        verify(userRepository).save(any());
    }

    @Test
    void createDuplicateEmailThrows() {
        when(userRepository.findByEmail("anna@club.ru"))
                .thenReturn(Optional.of(new ClubUserEntity()));
        assertThrows(IllegalArgumentException.class, () -> userService.create(dto()));
    }

    @Test
    void createBlankNameThrows() {
        ClubUserDto bad = dto();
        bad.setFullName("  ");
        assertThrows(IllegalArgumentException.class, () -> userService.create(bad));
    }

    @Test
    void findByRoleDelegatesToRepository() {
        when(userRepository.findByRole(UserRole.MEMBER)).thenReturn(List.of(new ClubUserEntity()));
        assertEquals(1, userService.findByRole(UserRole.MEMBER).size());
        verify(userRepository).findByRole(UserRole.MEMBER);
    }
}
