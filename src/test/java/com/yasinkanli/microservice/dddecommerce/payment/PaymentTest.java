package com.yasinkanli.microservice.dddecommerce.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.yasinkanli.microservice.dddecommerce.payment.domain.Payment;
import com.yasinkanli.microservice.dddecommerce.payment.domain.PaymentEvent;
import com.yasinkanli.microservice.dddecommerce.payment.domain.PaymentStatus;
import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainException;
import com.yasinkanli.microservice.dddecommerce.shared.domain.Money;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PaymentTest {

  private Payment bekleyenOdeme() {
    return Payment.initiate(UUID.randomUUID(), Money.tl("1000"));
  }

  @Test
  void tamamlananOdemeEventUretir() {
    Payment payment = bekleyenOdeme();
    payment.complete();

    assertThat(payment.status()).isEqualTo(PaymentStatus.COMPLETED);
    assertThat(payment.pullDomainEvents()).singleElement().isInstanceOf(PaymentEvent.Completed.class);
  }

  @Test
  void tamamlanmisOdemeIadeEdilir() {
    Payment payment = bekleyenOdeme();
    payment.complete();

    payment.refund("Stok yetersiz");

    assertThat(payment.status()).isEqualTo(PaymentStatus.REFUNDED);
    assertThat(payment.isRefundable()).isFalse();
  }

  @Test
  void basarisizOdemeIadeEdilemez() {
    Payment payment = bekleyenOdeme();
    payment.fail("Kart limiti yetersiz");

    assertThatThrownBy(() -> payment.refund("neden"))
        .isInstanceOf(DomainException.class)
        .hasMessageContaining("Sadece tamamlanmış ödeme iade edilebilir");
  }

}
