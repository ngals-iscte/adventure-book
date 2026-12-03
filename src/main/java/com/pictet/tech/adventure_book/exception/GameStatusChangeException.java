package com.pictet.tech.adventure_book.exception;

public class GameStatusChangeException extends RuntimeException {
  public GameStatusChangeException(String message) {
    super(message);
  }
}
