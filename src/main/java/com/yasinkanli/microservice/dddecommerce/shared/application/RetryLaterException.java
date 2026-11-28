package com.yasinkanli.microservice.dddecommerce.shared.application;

public class RetryLaterException extends RuntimeException {

  public RetryLaterException(String message) {
    super(message);
  }
}
