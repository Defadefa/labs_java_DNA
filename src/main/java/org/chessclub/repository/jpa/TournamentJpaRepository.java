package org.chessclub.repository.jpa;

import org.chessclub.entity.TournamentEntity;
import org.chessclub.enums.TournamentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TournamentJpaRepository extends JpaRepository<TournamentEntity, Long> {

    List<TournamentEntity> findByStatus(TournamentStatus status);

    List<TournamentEntity> findByNameContainingIgnoreCase(String namePart);
}
