package com.yasinkanli.microservice.dddecommerce.payment.infrastructure;

import com.yasinkanli.microservice.dddecommerce.payment.application.PaymentService;
import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainException;
import com.yasinkanli.microservice.dddecommerce.shared.domain.Money;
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
class PaymentKafkaListener {

  private static final Logger log = LoggerFactory.getLogger(PaymentKafkaListener.class);

  private final PaymentService paymentService;
  private final JsonMapper jsonMapper;

  PaymentKafkaListener(PaymentService paymentService, JsonMapper jsonMapper) {
    this.paymentService = paymentService;
    this.jsonMapper = jsonMapper;
  }

  @KafkaListener(topics = {Topics.ORDER_EVENTS, Topics.INVENTORY_EVENTS}, groupId = "payment-service")
  void onMessage(ConsumerRecord<String, String> record) {
    String eventType = EventHeaders.eventType(record);
    String payload = record.value();
    try {
      switch (eventType) {
        case "OrderPlaced" -> {
          PaymentInboundMessages.OrderPlaced message = jsonMapper.readValue(payload, PaymentInboundMessages.OrderPlaced.class);
          paymentService.onOrderPlaced(UUID.fromString(message.orderId()), Money.of(message.totalAmount(), message.currency()));
        }
        case "OrderCancelled" -> {
          PaymentInboundMessages.OrderCancelled message = jsonMapper.readValue(payload, PaymentInboundMessages.OrderCancelled.class);
          paymentService.refundForOrder(UUID.fromString(message.orderId()), "Sipariş iptal edildi: " + message.reason());
        }
        case "StockReservationFailed" -> {
          PaymentInboundMessages.StockReservationFailed message = jsonMapper.readValue(payload, PaymentInboundMessages.StockReservationFailed.class);
          paymentService.refundForOrder(UUID.fromString(message.orderId()), message.reason());
        }
        default -> log.debug("[payment] İlgilenmediğim event: {}", eventType);
      }
    } catch (DomainException exception) {
      log.warn("[payment] Event işlenemedi, tip={} sebep={}", eventType, exception.getMessage());
    }
  }
}
