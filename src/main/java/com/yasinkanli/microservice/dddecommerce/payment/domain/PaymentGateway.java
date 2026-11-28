package com.yasinkanli.microservice.dddecommerce.payment.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.Money;
import java.util.UUID;

public interface PaymentGateway {

  ChargeResult charge(UUID orderId, Money amount);

  void refund(UUID orderId, Money amount);

  record ChargeResult(boolean successful, String failureReason) {

    public static ChargeResult success() {
      return new ChargeResult(true, null);
    }

    public static ChargeResult failure(String reason) {
      return new ChargeResult(false, reason);
    }
  }
}
