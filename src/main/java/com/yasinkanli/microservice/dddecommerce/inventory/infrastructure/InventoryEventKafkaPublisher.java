package com.yasinkanli.microservice.dddecommerce.inventory.infrastructure;

import com.yasinkanli.microservice.dddecommerce.inventory.application.InventoryEventPublisher;
import com.yasinkanli.microservice.dddecommerce.inventory.domain.InventoryEvent;
import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainEvent;
import com.yasinkanli.microservice.dddecommerce.shared.infrastructure.messaging.KafkaEventSender;
import com.yasinkanli.microservice.dddecommerce.shared.infrastructure.messaging.Topics;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
class InventoryEventKafkaPublisher implements InventoryEventPublisher {

  private final KafkaEventSender sender;

  InventoryEventKafkaPublisher(KafkaEventSender sender) {
    this.sender = sender;
  }

  @Override
  public void publish(List<DomainEvent> events) {
    for (DomainEvent event : events) {
      if (event instanceof InventoryEvent inventoryEvent) {
        publish(inventoryEvent);
      }
    }
  }

  private void publish(InventoryEvent event) {
    switch (event) {
      case InventoryEvent.OrderStockReserved orderStockReserved -> sender.send(Topics.INVENTORY_EVENTS, orderStockReserved.orderId().toString(),
          "StockReserved", new InventoryMessages.StockReserved(orderStockReserved.orderId().toString(), orderStockReserved.occurredAt()));
      case InventoryEvent.OrderStockReservationFailed orderStockReservationFailed -> sender.send(Topics.INVENTORY_EVENTS,
          orderStockReservationFailed.orderId().toString(), "StockReservationFailed",
          new InventoryMessages.StockReservationFailed(orderStockReservationFailed.orderId().toString(), orderStockReservationFailed.reason(), orderStockReservationFailed.occurredAt()));
    }
  }
}
