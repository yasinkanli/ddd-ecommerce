package com.yasinkanli.microservice.dddecommerce.shared.api;

import com.yasinkanli.microservice.dddecommerce.shared.domain.AggregateNotFoundException;
import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

  @ExceptionHandler(AggregateNotFoundException.class)
  ResponseEntity<ApiError> kayitBulunamadi(AggregateNotFoundException exception) {
    return hata(HttpStatus.NOT_FOUND, "Kayıt bulunamadı", exception.getMessage());
  }

  @ExceptionHandler(DomainException.class)
  ResponseEntity<ApiError> isKuraliIhlali(DomainException exception) {
    return hata(HttpStatus.UNPROCESSABLE_ENTITY, "İş kuralı ihlali", exception.getMessage());
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  ResponseEntity<ApiError> gecersizIstek(HttpMessageNotReadableException exception) {
    return hata(HttpStatus.BAD_REQUEST, "Geçersiz istek",
        "İstek gövdesi okunamadı, JSON formatını ve alan tiplerini kontrol edin");
  }

  private ResponseEntity<ApiError> hata(HttpStatus status, String title, String detail) {
    return ResponseEntity.status(status).body(new ApiError(status.value(), title, detail));
  }
}
