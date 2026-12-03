package com.pictet.tech.adventure_book.model.entities;

import com.pictet.tech.adventure_book.model.enums.Difficulty;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class AdventureBook {

  @Id @GeneratedValue private UUID id;

  @Column(nullable = false, unique = true, length = 25)
  private String title;

  private String author;

  @ElementCollection
  @CollectionTable(
      name = "adventure_book_categories",
      joinColumns = @JoinColumn(name = "adventure_book_id"))
  private Set<String> categories = new HashSet<>();

  @Enumerated(EnumType.STRING)
  private Difficulty difficulty;

  @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
  @OrderBy("number")
  private List<Section> sections = new ArrayList<>();

  public boolean addCategory(String category) {
    return this.categories.add(category);
  }

  public boolean removeCategory(String category) {
    return this.categories.remove(category);
  }
}
