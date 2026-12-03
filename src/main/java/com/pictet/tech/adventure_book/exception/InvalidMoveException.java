package com.pictet.tech.adventure_book.exception;

public class InvalidMoveException extends RuntimeException {
  public InvalidMoveException(String message) {
    super(message);
  }
}
