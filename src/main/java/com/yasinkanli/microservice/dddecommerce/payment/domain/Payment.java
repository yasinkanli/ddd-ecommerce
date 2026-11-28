package com.yasinkanli.microservice.dddecommerce.payment.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.AggregateRoot;
import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainException;
import com.yasinkanli.microservice.dddecommerce.shared.domain.Money;
import java.time.Instant;
import java.util.UUID;

public class Payment extends AggregateRoot<PaymentId> {

  private final UUID orderId;
  private final Money amount;
  private final Instant createdAt = Instant.now();
  private PaymentStatus status = PaymentStatus.PENDING;
  private String failureReason;
  private String refundReason;

  private Payment(PaymentId id, UUID orderId, Money amount) {
    super(id);
    this.orderId = orderId;
    this.amount = amount;
  }

  public static Payment initiate(UUID orderId, Money amount) {
    return new Payment(PaymentId.generate(), orderId, amount);
  }

  public void complete() {
    requireStatus(PaymentStatus.PENDING, "Sadece bekleyen ödeme tamamlanabilir");
    status = PaymentStatus.COMPLETED;
    registerEvent(new PaymentEvent.Completed(id(), orderId, amount, Instant.now()));
  }

  public void fail(String reason) {
    requireStatus(PaymentStatus.PENDING, "Sadece bekleyen ödeme başarısız olabilir");
    status = PaymentStatus.FAILED;
    failureReason = reason;
    registerEvent(new PaymentEvent.Failed(id(), orderId, failureReason, Instant.now()));
  }

  public void refund(String reason) {
    requireStatus(PaymentStatus.COMPLETED, "Sadece tamamlanmış ödeme iade edilebilir");
    status = PaymentStatus.REFUNDED;
    refundReason = reason;
    registerEvent(new PaymentEvent.Refunded(id(), orderId, amount, refundReason, Instant.now()));
  }

  public boolean isRefundable() {
    return status == PaymentStatus.COMPLETED;
  }

  public UUID orderId() {
    return orderId;
  }

  public Money amount() {
    return amount;
  }

  public PaymentStatus status() {
    return status;
  }

  public String failureReason() {
    return failureReason;
  }

  public String refundReason() {
    return refundReason;
  }

  public Instant createdAt() {
    return createdAt;
  }

  private void requireStatus(PaymentStatus expected, String message) {
    if (status != expected) {
      throw new DomainException(message + ". Mevcut durum: " + status);
    }
  }
}
