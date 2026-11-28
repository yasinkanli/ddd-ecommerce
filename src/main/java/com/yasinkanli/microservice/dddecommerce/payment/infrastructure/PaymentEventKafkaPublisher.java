package com.yasinkanli.microservice.dddecommerce.payment.infrastructure;

import com.yasinkanli.microservice.dddecommerce.payment.application.PaymentEventPublisher;
import com.yasinkanli.microservice.dddecommerce.payment.domain.PaymentEvent;
import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainEvent;
import com.yasinkanli.microservice.dddecommerce.shared.infrastructure.messaging.KafkaEventSender;
import com.yasinkanli.microservice.dddecommerce.shared.infrastructure.messaging.Topics;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
class PaymentEventKafkaPublisher implements PaymentEventPublisher {

  private final KafkaEventSender sender;

  PaymentEventKafkaPublisher(KafkaEventSender sender) {
    this.sender = sender;
  }

  @Override
  public void publish(List<DomainEvent> events) {
    for (DomainEvent event : events) {
      if (event instanceof PaymentEvent paymentEvent) {
        publish(paymentEvent);
      }
    }
  }

  private void publish(PaymentEvent event) {
    String key = event.orderId().toString();
    switch (event) {
      case PaymentEvent.Completed completed -> sender.send(Topics.PAYMENT_EVENTS, key, "PaymentCompleted",
          new PaymentMessages.PaymentCompleted(key, completed.paymentId().toString(), completed.amount().amount(),
              completed.amount().currency(), completed.occurredAt()));
      case PaymentEvent.Failed failed -> sender.send(Topics.PAYMENT_EVENTS, key, "PaymentFailed",
          new PaymentMessages.PaymentFailed(key, failed.paymentId().toString(), failed.reason(), failed.occurredAt()));
      case PaymentEvent.Refunded refunded -> sender.send(Topics.PAYMENT_EVENTS, key, "PaymentRefunded",
          new PaymentMessages.PaymentRefunded(key, refunded.paymentId().toString(), refunded.amount().amount(),
              refunded.amount().currency(), refunded.reason(), refunded.occurredAt()));
    }
  }
}
