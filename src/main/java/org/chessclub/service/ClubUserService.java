package org.chessclub.service;

import lombok.RequiredArgsConstructor;
import org.chessclub.dto.ClubUserDto;
import org.chessclub.entity.ClubUserEntity;
import org.chessclub.enums.UserRole;
import org.chessclub.repository.jpa.ClubUserJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class ClubUserService {

    private final ClubUserJpaRepository userRepository;

    @Transactional
    public ClubUserEntity create(ClubUserDto dto) {
        validate(dto);
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email уже занят: " + dto.getEmail());
        }
        ClubUserEntity entity = toEntity(new ClubUserEntity(), dto);
        return userRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public ClubUserEntity findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Пользователь не найден: " + id));
    }

    @Transactional(readOnly = true)
    public List<ClubUserEntity> findAll() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<ClubUserEntity> findByRole(UserRole role) {
        return userRepository.findByRole(role);
    }

    @Transactional(readOnly = true)
    public List<ClubUserEntity> searchByName(String namePart) {
        return userRepository.findByFullNameContainingIgnoreCase(namePart);
    }

    @Transactional(readOnly = true)
    public ClubUserEntity findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("Пользователь не найден: " + email));
    }

    @Transactional
    public ClubUserEntity update(Long id, ClubUserDto dto) {
        validate(dto);
        ClubUserEntity existing = findById(id);
        if (!existing.getEmail().equalsIgnoreCase(dto.getEmail())
                && userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email уже занят: " + dto.getEmail());
        }
        return userRepository.save(toEntity(existing, dto));
    }

    @Transactional
    public void delete(Long id) {
        ClubUserEntity existing = findById(id);
        userRepository.delete(existing);
    }

    private void validate(ClubUserDto dto) {
        if (dto.getFullName() == null || dto.getFullName().isBlank()) {
            throw new IllegalArgumentException("Имя пользователя не может быть пустым");
        }
        if (dto.getEmail() == null || !dto.getEmail().contains("@")) {
            throw new IllegalArgumentException("Некорректный email: " + dto.getEmail());
        }
        if (dto.getRating() != null && dto.getRating() < 0) {
            throw new IllegalArgumentException("Рейтинг не может быть отрицательным");
        }
    }

    private ClubUserEntity toEntity(ClubUserEntity entity, ClubUserDto dto) {
        entity.setFullName(dto.getFullName().trim());
        entity.setEmail(dto.getEmail().trim());
        entity.setRole(dto.getRole());
        entity.setRating(dto.getRating());
        entity.setActive(dto.isActive());
        entity.setJoinDate(dto.getJoinDate());
        return entity;
    }
}
