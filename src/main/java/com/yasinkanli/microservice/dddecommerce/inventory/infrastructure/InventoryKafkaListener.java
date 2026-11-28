package com.yasinkanli.microservice.dddecommerce.inventory.infrastructure;

import com.yasinkanli.microservice.dddecommerce.inventory.application.InventoryService;
import com.yasinkanli.microservice.dddecommerce.inventory.application.ReservationRequest;
import com.yasinkanli.microservice.dddecommerce.inventory.domain.Sku;
import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainException;
import com.yasinkanli.microservice.dddecommerce.shared.infrastructure.messaging.EventHeaders;
import com.yasinkanli.microservice.dddecommerce.shared.infrastructure.messaging.Topics;
import java.util.UUID;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
class InventoryKafkaListener {

  private static final Logger log = LoggerFactory.getLogger(InventoryKafkaListener.class);

  private final InventoryService inventory;
  private final JsonMapper jsonMapper;

  InventoryKafkaListener(InventoryService inventory, JsonMapper jsonMapper) {
    this.inventory = inventory;
    this.jsonMapper = jsonMapper;
  }

  @KafkaListener(topics = {Topics.ORDER_EVENTS, Topics.PAYMENT_EVENTS, Topics.SHIPPING_EVENTS},
      groupId = "inventory-service")
  void onMessage(ConsumerRecord<String, String> record) {
    String eventType = EventHeaders.eventType(record);
    String payload = record.value();
    try {
      switch (eventType) {
        case "OrderPlaced" -> {
          InventoryInboundMessages.OrderPlaced message = jsonMapper.readValue(payload, InventoryInboundMessages.OrderPlaced.class);
          inventory.onOrderPlaced(UUID.fromString(message.orderId()), message.lines().stream()
              .map(line -> new ReservationRequest.Line(new Sku(line.productId()), line.quantity()))
              .toList());
        }
        case "PaymentCompleted" -> inventory.onPaymentCompleted(UUID.fromString(
            jsonMapper.readValue(payload, InventoryInboundMessages.PaymentCompleted.class).orderId()));
        case "OrderCancelled" -> inventory.onOrderCancelled(UUID.fromString(
            jsonMapper.readValue(payload, InventoryInboundMessages.OrderCancelled.class).orderId()));
        case "ShipmentDispatched" -> inventory.onShipmentDispatched(UUID.fromString(
            jsonMapper.readValue(payload, InventoryInboundMessages.ShipmentDispatched.class).orderId()));
        default -> log.debug("[inventory] İlgilenmediğim event: {}", eventType);
      }
    } catch (DomainException exception) {
      log.warn("[inventory] Event işlenemedi, tip={} sebep={}", eventType, exception.getMessage());
    }
  }
}
