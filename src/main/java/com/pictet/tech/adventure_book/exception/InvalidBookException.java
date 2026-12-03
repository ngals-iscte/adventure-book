package com.pictet.tech.adventure_book.exception;

import java.util.List;
import lombok.Getter;

@Getter
public class InvalidBookException extends RuntimeException {

  private final List<String> errors;

  public InvalidBookException(List<String> errors) {
    super("Book is invalid: " + errors.size() + " error(s)");
    this.errors = List.copyOf(errors);
  }
}
