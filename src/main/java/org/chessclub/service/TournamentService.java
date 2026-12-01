package org.chessclub.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.chessclub.dto.StandingsEntryDto;
import org.chessclub.dto.TournamentDto;
import org.chessclub.entity.ClubUserEntity;
import org.chessclub.entity.GameEntity;
import org.chessclub.entity.TournamentEntity;
import org.chessclub.enums.GameResult;
import org.chessclub.enums.TournamentStatus;
import org.chessclub.exception.InvalidDataException;
import org.chessclub.exception.ResourceNotFoundException;
import org.chessclub.repository.jpa.ClubUserJpaRepository;
import org.chessclub.repository.jpa.TournamentJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class TournamentService {

    private final TournamentJpaRepository tournamentRepository;
    private final ClubUserJpaRepository userRepository;

    @Transactional
    public TournamentEntity create(TournamentDto dto) {
        log.info("Создание турнира: name={}", dto.getName());
        validate(dto);
        TournamentEntity entity = new TournamentEntity();
        entity.setName(dto.getName().trim());
        entity.setDate(dto.getDate());
        entity.setStatus(dto.getStatus() == null ? TournamentStatus.PLANNED : dto.getStatus());
        entity.setParticipants(resolveParticipants(dto.getParticipantIds()));
        return tournamentRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public TournamentEntity findById(Long id) {
        return tournamentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Турнир не найден: " + id));
    }

    @Transactional(readOnly = true)
    public List<TournamentEntity> findAll() {
        return tournamentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<TournamentEntity> findByStatus(TournamentStatus status) {
        return tournamentRepository.findByStatus(status);
    }

    @Transactional(readOnly = true)
    public List<TournamentEntity> searchByName(String namePart) {
        return tournamentRepository.findByNameContainingIgnoreCase(namePart);
    }

    @Transactional
    public TournamentEntity update(Long id, TournamentDto dto) {
        validate(dto);
        TournamentEntity existing = findById(id);
        existing.setName(dto.getName().trim());
        existing.setDate(dto.getDate());
        existing.setStatus(dto.getStatus());
        existing.setParticipants(resolveParticipants(dto.getParticipantIds()));
        return tournamentRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        TournamentEntity existing = findById(id);
        tournamentRepository.delete(existing);
    }

    @Transactional
    public TournamentEntity addParticipant(Long tournamentId, Long userId) {
        TournamentEntity tournament = findById(tournamentId);
        ClubUserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден: " + userId));
        tournament.getParticipants().add(user);
        return tournamentRepository.save(tournament);
    }

    @Transactional
    public TournamentEntity removeParticipant(Long tournamentId, Long userId) {
        TournamentEntity tournament = findById(tournamentId);
        tournament.getParticipants().removeIf(u -> u.getId().equals(userId));
        return tournamentRepository.save(tournament);
    }

    @Transactional(readOnly = true)
    public List<StandingsEntryDto> standings(Long tournamentId) {
        TournamentEntity tournament = findById(tournamentId);
        List<StandingsEntryDto> rows = new ArrayList<>();
        for (ClubUserEntity player : tournament.getParticipants()) {
            rows.add(new StandingsEntryDto(
                    player.getId(),
                    player.getFullName(),
                    pointsFor(tournament, player.getId()),
                    player.getRating()));
        }
        rows.sort((a, b) -> {
            int byPoints = Double.compare(b.getPoints(), a.getPoints());
            if (byPoints != 0) {
                return byPoints;
            }
            int ra = a.getRating() == null ? 0 : a.getRating();
            int rb = b.getRating() == null ? 0 : b.getRating();
            return Integer.compare(rb, ra);
        });
        return rows;
    }

    private double pointsFor(TournamentEntity tournament, Long playerId) {
        double points = 0.0;
        for (GameEntity game : tournament.getGames()) {
            boolean isWhite = game.getWhite().getId().equals(playerId);
            boolean isBlack = game.getBlack().getId().equals(playerId);
            if (!isWhite && !isBlack) {
                continue;
            }
            if (game.getResult() == GameResult.DRAW) {
                points += 0.5;
            } else if (game.getResult() == GameResult.WHITE_WIN && isWhite) {
                points += 1.0;
            } else if (game.getResult() == GameResult.BLACK_WIN && isBlack) {
                points += 1.0;
            }
        }
        return points;
    }

    private Set<ClubUserEntity> resolveParticipants(Set<Long> ids) {
        Set<ClubUserEntity> result = new LinkedHashSet<>();
        if (ids == null) {
            return result;
        }
        for (Long id : ids) {
            ClubUserEntity user = userRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден: " + id));
            result.add(user);
        }
        return result;
    }

    private void validate(TournamentDto dto) {
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new InvalidDataException("Название турнира не может быть пустым");
        }
    }
}
