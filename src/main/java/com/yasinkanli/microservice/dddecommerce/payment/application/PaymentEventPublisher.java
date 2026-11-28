package com.yasinkanli.microservice.dddecommerce.payment.application;

import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainEvent;
import java.util.List;

public interface PaymentEventPublisher {

  void publish(List<DomainEvent> events);
}
