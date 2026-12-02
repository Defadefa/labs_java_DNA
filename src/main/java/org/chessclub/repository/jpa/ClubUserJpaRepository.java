package org.chessclub.repository.jpa;

import org.chessclub.entity.ClubUserEntity;
import org.chessclub.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClubUserJpaRepository extends JpaRepository<ClubUserEntity, Long> {

    List<ClubUserEntity> findByRole(UserRole role);

    List<ClubUserEntity> findByFullNameContainingIgnoreCase(String namePart);

    Optional<ClubUserEntity> findByEmail(String email);
}
