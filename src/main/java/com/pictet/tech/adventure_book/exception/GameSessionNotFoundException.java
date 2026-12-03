package com.pictet.tech.adventure_book.exception;

public class GameSessionNotFoundException extends RuntimeException {
  public GameSessionNotFoundException(String message) {
    super(message);
  }
}
