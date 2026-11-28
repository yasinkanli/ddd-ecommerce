package com.yasinkanli.microservice.dddecommerce.shipping.infrastructure;

import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainException;
import com.yasinkanli.microservice.dddecommerce.shared.infrastructure.messaging.EventHeaders;
import com.yasinkanli.microservice.dddecommerce.shared.infrastructure.messaging.Topics;
import com.yasinkanli.microservice.dddecommerce.shipping.application.ShippingService;
import com.yasinkanli.microservice.dddecommerce.shipping.domain.DeliveryAddress;
import java.util.UUID;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
class ShippingKafkaListener {

  private static final Logger log = LoggerFactory.getLogger(ShippingKafkaListener.class);

  private final ShippingService shipping;
  private final JsonMapper jsonMapper;

  ShippingKafkaListener(ShippingService shipping, JsonMapper jsonMapper) {
    this.shipping = shipping;
    this.jsonMapper = jsonMapper;
  }

  @KafkaListener(topics = {Topics.ORDER_EVENTS, Topics.INVENTORY_EVENTS}, groupId = "shipping-service")
  void onMessage(ConsumerRecord<String, String> record) {
    String eventType = EventHeaders.eventType(record);
    String payload = record.value();
    try {
      switch (eventType) {
        case "OrderPlaced" -> {
          ShippingInboundMessages.OrderPlaced message = jsonMapper.readValue(payload, ShippingInboundMessages.OrderPlaced.class);
          ShippingInboundMessages.Address address = message.shippingAddress();
          shipping.onOrderPlaced(UUID.fromString(message.orderId()),
              new DeliveryAddress(address.recipientName(), address.city(), address.district(), address.addressLine(), address.postalCode()));
        }
        case "StockReserved" -> shipping.onStockReserved(UUID.fromString(
            jsonMapper.readValue(payload, ShippingInboundMessages.StockReserved.class).orderId()));
        case "OrderCancelled" -> {
          ShippingInboundMessages.OrderCancelled message = jsonMapper.readValue(payload, ShippingInboundMessages.OrderCancelled.class);
          shipping.onOrderCancelled(UUID.fromString(message.orderId()), "Sipariş iptal edildi: " + message.reason());
        }
        default -> log.debug("[shipping] İlgilenmediğim event: {}", eventType);
      }
    } catch (DomainException exception) {
      log.warn("[shipping] Event işlenemedi, tip={} sebep={}", eventType, exception.getMessage());
    }
  }
}
