package com.yasinkanli.microservice.dddecommerce.inventory.application;

import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainEvent;
import java.util.List;

public interface InventoryEventPublisher {

  void publish(List<DomainEvent> events);
}
