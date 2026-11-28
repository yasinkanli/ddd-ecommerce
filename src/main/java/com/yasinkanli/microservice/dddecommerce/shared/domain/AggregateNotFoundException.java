package com.yasinkanli.microservice.dddecommerce.shared.domain;

public class AggregateNotFoundException extends DomainException {

  public AggregateNotFoundException(String aggregateAdi, Object id) {
    super(aggregateAdi + " bulunamadı: " + id);
  }
}
