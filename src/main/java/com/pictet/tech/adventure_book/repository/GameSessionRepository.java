package com.pictet.tech.adventure_book.repository;

import com.pictet.tech.adventure_book.model.entities.GameSession;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GameSessionRepository extends JpaRepository<GameSession, UUID> {}
