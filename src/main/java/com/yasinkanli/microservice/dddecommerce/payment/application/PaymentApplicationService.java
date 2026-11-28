package com.yasinkanli.microservice.dddecommerce.payment.application;

import com.yasinkanli.microservice.dddecommerce.payment.domain.Payment;
import com.yasinkanli.microservice.dddecommerce.payment.domain.PaymentGateway;
import com.yasinkanli.microservice.dddecommerce.payment.domain.PaymentRepository;
import com.yasinkanli.microservice.dddecommerce.shared.domain.AggregateNotFoundException;
import com.yasinkanli.microservice.dddecommerce.shared.domain.Money;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PaymentApplicationService implements PaymentService {

  private static final Logger log = LoggerFactory.getLogger(PaymentApplicationService.class);

  private final PaymentRepository payments;
  private final PaymentGateway gateway;
  private final PaymentEventPublisher publisher;

  public PaymentApplicationService(PaymentRepository payments, PaymentGateway gateway,
                                   PaymentEventPublisher publisher) {
    this.payments = payments;
    this.gateway = gateway;
    this.publisher = publisher;
  }

  @Override
  public void onOrderPlaced(UUID orderId, Money amount) {
    if (payments.findByOrderId(orderId).isPresent()) {
      log.info("[payment] Bu sipariş için ödeme zaten var, atlanıyor: {}", orderId);
      return;
    }
    Payment payment = Payment.initiate(orderId, amount);
    PaymentGateway.ChargeResult result = gateway.charge(orderId, amount);
    if (result.successful()) {
      payment.complete();
    } else {
      payment.fail(result.failureReason());
    }
    saveAndPublish(payment);
  }

  @Override
  public void refundForOrder(UUID orderId, String reason) {
    payments.findByOrderId(orderId).filter(Payment::isRefundable).ifPresent(payment -> {
      gateway.refund(orderId, payment.amount());
      payment.refund(reason);
      saveAndPublish(payment);
    });
  }

  @Override
  public PaymentView getByOrderId(UUID orderId) {
    return payments.findByOrderId(orderId).map(PaymentView::from)
        .orElseThrow(() -> new AggregateNotFoundException("Ödeme", orderId));
  }

  private void saveAndPublish(Payment payment) {
    payments.save(payment);
    publisher.publish(payment.pullDomainEvents());
  }
}
