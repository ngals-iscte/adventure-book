package com.pictet.tech.adventure_book.repository;

import com.pictet.tech.adventure_book.model.entities.Section;
import com.pictet.tech.adventure_book.model.enums.SectionType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SectionRepository extends JpaRepository<Section, UUID> {

  Section findByBook_IdAndType(UUID bookId, SectionType type);

  Optional<Section> findByBook_IdAndNumber(UUID bookId, Integer number);
}
