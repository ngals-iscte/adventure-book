package com.pictet.tech.adventure_book.exception;

public class UsernameNotAvailableException extends RuntimeException {
  public UsernameNotAvailableException() {
    super("Username invalid or unavailable");
  }
}
