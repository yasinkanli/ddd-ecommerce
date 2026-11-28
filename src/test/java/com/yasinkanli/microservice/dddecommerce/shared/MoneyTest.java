package com.yasinkanli.microservice.dddecommerce.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainException;
import com.yasinkanli.microservice.dddecommerce.shared.domain.Money;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MoneyTest {

  @Test
  void ayniDegerdekiParalarEsittir() {
    assertThat(Money.tl("10")).isEqualTo(Money.tl("10.00"));
  }

  @Test
  void toplamVeCarpimYapilir() {
    assertThat(Money.tl("10.50").times(3).plus(Money.tl("1"))).isEqualTo(Money.tl("32.50"));
  }

  @Test
  void negatifTutarKabulEdilmez() {
    assertThatThrownBy(() -> Money.tl(new BigDecimal("-1")))
        .isInstanceOf(DomainException.class)
        .hasMessage("Tutar negatif olamaz");
  }

  @Test
  void farkliParaBirimleriToplanamaz() {
    assertThatThrownBy(() -> Money.tl("1").plus(Money.of(BigDecimal.ONE, "USD")))
        .isInstanceOf(DomainException.class)
        .hasMessageContaining("Farklı para birimleri");
  }
}
