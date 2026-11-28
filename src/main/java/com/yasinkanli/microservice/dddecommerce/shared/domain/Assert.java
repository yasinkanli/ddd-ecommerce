package com.yasinkanli.microservice.dddecommerce.shared.domain;

public final class Assert {

  private Assert() {
  }

  public static <T> T notNull(T value, String alanAdi) {
    if (value == null) {
      throw new DomainException(alanAdi + " boş olamaz");
    }
    return value;
  }

  public static String notBlank(String value, String alanAdi) {
    if (value == null || value.isBlank()) {
      throw new DomainException(alanAdi + " boş olamaz");
    }
    return value.trim();
  }

  public static int positive(int value, String alanAdi) {
    if (value <= 0) {
      throw new DomainException(alanAdi + " sıfırdan büyük olmalı");
    }
    return value;
  }
}
