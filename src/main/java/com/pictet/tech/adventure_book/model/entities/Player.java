package com.pictet.tech.adventure_book.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Player {
  @Id @GeneratedValue private UUID id;

  @Column(nullable = false, unique = true, length = 10)
  private String username;

  @OneToMany(mappedBy = "player")
  private List<GameSession> gameSessionList = new ArrayList<>();
}
