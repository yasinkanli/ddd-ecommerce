package com.yasinkanli.microservice.dddecommerce.order.application;

import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainEvent;
import java.util.List;

public interface OrderEventPublisher {

  void publish(List<DomainEvent> events);
}
