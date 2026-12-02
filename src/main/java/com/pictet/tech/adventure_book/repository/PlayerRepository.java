package com.pictet.tech.adventure_book.repository;

import com.pictet.tech.adventure_book.model.entities.Player;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlayerRepository extends JpaRepository<Player, UUID> {
  Optional<Player> findPlayerByUsername(String username);
}
