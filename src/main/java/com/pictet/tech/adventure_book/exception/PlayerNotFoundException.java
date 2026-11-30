package com.pictet.tech.adventure_book.exception;

public class PlayerNotFoundException extends RuntimeException {
  public PlayerNotFoundException() {
    super("Username not registered");
  }
}
