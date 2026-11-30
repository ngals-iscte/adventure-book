package com.pictet.tech.adventure_book.repository;

import com.pictet.tech.adventure_book.model.entities.AdventureBook;
import com.pictet.tech.adventure_book.model.enums.Difficulty;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AdventureBookRepository extends JpaRepository<AdventureBook, UUID> {

  @Query(
      """
      SELECT DISTINCT b FROM AdventureBook b
      WHERE (:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%')))
      AND (:author IS NULL OR LOWER(b.author) LIKE LOWER(CONCAT('%', :author, '%')))
      AND (:category IS NULL OR :category MEMBER OF b.categories)
      AND (:difficulty IS NULL OR b.difficulty = :difficulty)
      """)
  List<AdventureBook> searchBooks(
      @Param("title") String title,
      @Param("author") String author,
      @Param("category") String category,
      @Param("difficulty") Difficulty difficulty);

  AdventureBook getAdventureBookById(UUID id);
}
