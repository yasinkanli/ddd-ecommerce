package com.yasinkanli.microservice.dddecommerce.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.yasinkanli.microservice.dddecommerce.order.domain.CustomerId;
import com.yasinkanli.microservice.dddecommerce.order.domain.Order;
import com.yasinkanli.microservice.dddecommerce.order.domain.OrderEvent;
import com.yasinkanli.microservice.dddecommerce.order.domain.OrderStatus;
import com.yasinkanli.microservice.dddecommerce.order.domain.ProductId;
import com.yasinkanli.microservice.dddecommerce.order.domain.ShippingAddress;
import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainException;
import com.yasinkanli.microservice.dddecommerce.shared.domain.Money;
import org.junit.jupiter.api.Test;

class OrderTest {

  private static final ProductId KLAVYE = new ProductId("KLAVYE-001");

  private Order taslak() {
    return Order.draft(new CustomerId("musteri-1"),
        new ShippingAddress("Yasin Kanlı", "İstanbul", "Kadıköy", "Moda Cad. No:1", "34710"));
  }

  @Test
  void siparisVerilinceToplamHesaplanirVeEventUretilir() {
    Order order = taslak();
    order.addLine(KLAVYE, "Mekanik Klavye", 2, Money.tl("500"));
    order.addLine(new ProductId("MOUSE-001"), "Mouse", 1, Money.tl("250.50"));

    order.place();

    assertThat(order.status()).isEqualTo(OrderStatus.PLACED);
    assertThat(order.total()).isEqualTo(Money.tl("1250.50"));
    assertThat(order.pullDomainEvents()).singleElement().isInstanceOf(OrderEvent.Placed.class);
    assertThat(order.pullDomainEvents()).isEmpty();
  }

  @Test
  void ayniUrunEklenirseSatirBirlesir() {
    Order order = taslak();
    order.addLine(KLAVYE, "Mekanik Klavye", 2, Money.tl("500"));
    order.addLine(KLAVYE, "Mekanik Klavye", 3, Money.tl("500"));

    assertThat(order.lines()).singleElement().satisfies(line -> assertThat(line.quantity()).isEqualTo(5));
  }

  @Test
  void bosSiparisVerilemez() {
    assertThatThrownBy(() -> taslak().place())
        .isInstanceOf(DomainException.class)
        .hasMessage("Sipariş en az bir ürün içermelidir");
  }

  @Test
  void siparisVerildiktenSonraUrunEklenemez() {
    Order order = taslak();
    order.addLine(KLAVYE, "Mekanik Klavye", 1, Money.tl("500"));
    order.place();

    assertThatThrownBy(() -> order.addLine(KLAVYE, "Mekanik Klavye", 1, Money.tl("500")))
        .isInstanceOf(DomainException.class)
        .hasMessageContaining("Sipariş verildikten sonra ürün eklenemez");
  }

  @Test
  void satirlarDisaridanDegistirilemez() {
    Order order = taslak();
    order.addLine(KLAVYE, "Mekanik Klavye", 1, Money.tl("500"));

    assertThatThrownBy(() -> order.lines().clear()).isInstanceOf(UnsupportedOperationException.class);
  }

  @Test
  void odemeVeKargoAkisiDurumlariIlerletir() {
    Order order = taslak();
    order.addLine(KLAVYE, "Mekanik Klavye", 1, Money.tl("500"));
    order.place();

    order.markPaid();
    order.markShipped("TR0123456789");
    order.markDelivered();

    assertThat(order.status()).isEqualTo(OrderStatus.DELIVERED);
    assertThat(order.trackingNumber()).isEqualTo("TR0123456789");
  }

  @Test
  void odemeAlinmadanKargolanamaz() {
    Order order = taslak();
    order.addLine(KLAVYE, "Mekanik Klavye", 1, Money.tl("500"));
    order.place();

    assertThatThrownBy(() -> order.markShipped("TR0123456789"))
        .isInstanceOf(DomainException.class)
        .hasMessageContaining("Sadece ödemesi alınmış sipariş kargolanabilir");
  }

  @Test
  void kargolanmisSiparisIptalEdilemez() {
    Order order = taslak();
    order.addLine(KLAVYE, "Mekanik Klavye", 1, Money.tl("500"));
    order.place();
    order.markPaid();
    order.markShipped("TR0123456789");

    assertThatThrownBy(() -> order.cancel("vazgeçtim"))
        .isInstanceOf(DomainException.class)
        .hasMessageContaining("Sadece kargoya verilmemiş siparişler iptal edilebilir");
  }

  @Test
  void iptalSebebiKaydedilir() {
    Order order = taslak();
    order.addLine(KLAVYE, "Mekanik Klavye", 1, Money.tl("500"));
    order.place();

    order.cancel("Yanlış ürün seçtim");

    assertThat(order.status()).isEqualTo(OrderStatus.CANCELLED);
    assertThat(order.cancellationReason()).isEqualTo("Yanlış ürün seçtim");
  }

}
