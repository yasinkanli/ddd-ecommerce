package com.yasinkanli.microservice.dddecommerce.order.infrastructure;

import com.yasinkanli.microservice.dddecommerce.order.application.OrderService;
import com.yasinkanli.microservice.dddecommerce.order.domain.OrderId;
import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainException;
import com.yasinkanli.microservice.dddecommerce.shared.infrastructure.messaging.EventHeaders;
import com.yasinkanli.microservice.dddecommerce.shared.infrastructure.messaging.Topics;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
class OrderKafkaListener {

  private static final Logger log = LoggerFactory.getLogger(OrderKafkaListener.class);

  private final OrderService orders;
  private final JsonMapper jsonMapper;

  OrderKafkaListener(OrderService orders, JsonMapper jsonMapper) {
    this.orders = orders;
    this.jsonMapper = jsonMapper;
  }

  @KafkaListener(topics = {Topics.PAYMENT_EVENTS, Topics.SHIPPING_EVENTS}, groupId = "order-service")
  void onMessage(ConsumerRecord<String, String> record) {
    String eventType = EventHeaders.eventType(record);
    String payload = record.value();
    try {
      switch (eventType) {
        case "PaymentCompleted" -> orders.onPaymentCompleted(
            OrderId.of(read(payload, OrderInboundMessages.PaymentCompleted.class).orderId()));
        case "PaymentFailed" -> {
          OrderInboundMessages.PaymentFailed message = read(payload, OrderInboundMessages.PaymentFailed.class);
          orders.onPaymentFailed(OrderId.of(message.orderId()), message.reason());
        }
        case "PaymentRefunded" -> {
          OrderInboundMessages.PaymentRefunded message = read(payload, OrderInboundMessages.PaymentRefunded.class);
          orders.onPaymentRefunded(OrderId.of(message.orderId()), message.reason());
        }
        case "ShipmentDispatched" -> {
          OrderInboundMessages.ShipmentDispatched message = read(payload, OrderInboundMessages.ShipmentDispatched.class);
          orders.onShipmentDispatched(OrderId.of(message.orderId()), message.trackingNumber());
        }
        case "ShipmentDelivered" -> orders.onShipmentDelivered(
            OrderId.of(read(payload, OrderInboundMessages.ShipmentDelivered.class).orderId()));
        default -> log.debug("[order] İlgilenmediğim event: {}", eventType);
      }
    } catch (DomainException exception) {
      log.warn("[order] Event işlenemedi, tip={} sebep={}", eventType, exception.getMessage());
    }
  }

  private <T> T read(String payload, Class<T> type) {
    return jsonMapper.readValue(payload, type);
  }
}
