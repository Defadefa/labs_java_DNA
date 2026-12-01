package org.chessclub.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.chessclub.dto.GameDto;
import org.chessclub.entity.ClubUserEntity;
import org.chessclub.entity.GameEntity;
import org.chessclub.entity.TournamentEntity;
import org.chessclub.enums.GameResult;
import org.chessclub.exception.InvalidDataException;
import org.chessclub.exception.ResourceNotFoundException;
import org.chessclub.repository.jpa.ClubUserJpaRepository;
import org.chessclub.repository.jpa.GameJpaRepository;
import org.chessclub.repository.jpa.TournamentJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class GameService {

    private final GameJpaRepository gameRepository;
    private final ClubUserJpaRepository userRepository;
    private final TournamentJpaRepository tournamentRepository;

    @Transactional
    public GameEntity create(GameDto dto) {
        log.info("Создание партии: турнир={}, белые={}, чёрные={}",
                dto.getTournamentId(), dto.getWhiteId(), dto.getBlackId());
        validate(dto);
        return gameRepository.save(toEntity(new GameEntity(), dto));
    }

    @Transactional(readOnly = true)
    public GameEntity findById(Long id) {
        return gameRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Партия не найдена: " + id));
    }

    @Transactional(readOnly = true)
    public List<GameEntity> findAll() {
        return gameRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<GameEntity> findByTournament(Long tournamentId) {
        return gameRepository.findByTournamentId(tournamentId);
    }

    @Transactional(readOnly = true)
    public List<GameEntity> findByResult(GameResult result) {
        return gameRepository.findByResult(result);
    }

    @Transactional
    public GameEntity update(Long id, GameDto dto) {
        validate(dto);
        GameEntity existing = findById(id);
        return gameRepository.save(toEntity(existing, dto));
    }

    @Transactional
    public void delete(Long id) {
        GameEntity existing = findById(id);
        gameRepository.delete(existing);
    }

    private void validate(GameDto dto) {
        if (dto.getWhiteId() == null || dto.getBlackId() == null) {
            throw new InvalidDataException("Игроки не могут быть null");
        }
        if (dto.getWhiteId().equals(dto.getBlackId())) {
            throw new InvalidDataException("Игрок не может играть сам с собой");
        }
        if (dto.getTournamentId() == null) {
            throw new InvalidDataException("Турнир обязателен");
        }
    }

    private GameEntity toEntity(GameEntity entity, GameDto dto) {
        ClubUserEntity white = userRepository.findById(dto.getWhiteId())
                .orElseThrow(() -> new ResourceNotFoundException("Белые не найдены: " + dto.getWhiteId()));
        ClubUserEntity black = userRepository.findById(dto.getBlackId())
                .orElseThrow(() -> new ResourceNotFoundException("Чёрные не найдены: " + dto.getBlackId()));
        TournamentEntity tournament = tournamentRepository.findById(dto.getTournamentId())
                .orElseThrow(() -> new ResourceNotFoundException("Турнир не найден: " + dto.getTournamentId()));
        entity.setWhite(white);
        entity.setBlack(black);
        entity.setTournament(tournament);
        entity.setResult(dto.getResult());
        entity.setDate(dto.getDate());
        return entity;
    }
}
