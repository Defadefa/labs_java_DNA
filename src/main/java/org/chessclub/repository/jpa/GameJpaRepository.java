package org.chessclub.repository.jpa;

import org.chessclub.entity.GameEntity;
import org.chessclub.enums.GameResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameJpaRepository extends JpaRepository<GameEntity, Long> {

    List<GameEntity> findByTournamentId(Long tournamentId);

    List<GameEntity> findByResult(GameResult result);
}
