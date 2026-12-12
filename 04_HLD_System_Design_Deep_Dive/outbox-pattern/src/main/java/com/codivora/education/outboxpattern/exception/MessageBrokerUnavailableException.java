package com.codivora.education.outboxpattern.exception;

public class MessageBrokerUnavailableException extends RuntimeException {

  public MessageBrokerUnavailableException(String message) {
    super(message);
  }
}
