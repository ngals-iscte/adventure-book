package com.pictet.tech.adventure_book.exception;

public class SectionNotFoundException extends RuntimeException {
  public SectionNotFoundException(String message) {
    super(message);
  }
}
