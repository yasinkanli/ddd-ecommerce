package com.yasinkanli.microservice.dddecommerce.shipping.application;

import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainEvent;
import java.util.List;

public interface ShippingEventPublisher {

  void publish(List<DomainEvent> events);
}
