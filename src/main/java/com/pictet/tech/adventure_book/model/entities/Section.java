package com.pictet.tech.adventure_book.model.entities;

import com.pictet.tech.adventure_book.model.enums.SectionType;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"book_id", "section_number"}))
public class Section {
  @Id @GeneratedValue private UUID id;

  @Column(name = "section_number", nullable = false)
  private Integer number;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "book_id")
  private AdventureBook book;

  private String text;

  @Enumerated(EnumType.STRING)
  private SectionType type;

  @ElementCollection @OrderColumn private List<Option> options;
}
