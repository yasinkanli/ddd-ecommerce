package com.yasinkanli.microservice.dddecommerce.payment.infrastructure;

import com.yasinkanli.microservice.dddecommerce.payment.domain.PaymentGateway;
import com.yasinkanli.microservice.dddecommerce.shared.domain.Money;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
class FakePaymentGateway implements PaymentGateway {

  private static final Logger log = LoggerFactory.getLogger(FakePaymentGateway.class);
  private static final Money LIMIT = Money.tl("50000");

  @Override
  public ChargeResult charge(UUID orderId, Money amount) {
    if (amount.isGreaterThan(LIMIT)) {
      log.info("[payment] Tahsilat reddedildi: sipariş={} tutar={}", orderId, amount.amount());
      return ChargeResult.failure("Kart limiti yetersiz");
    }
    log.info("[payment] Tahsilat alındı: sipariş={} tutar={}", orderId, amount.amount());
    return ChargeResult.success();
  }

  @Override
  public void refund(UUID orderId, Money amount) {
    log.info("[payment] İade yapıldı: sipariş={} tutar={}", orderId, amount.amount());
  }
}
