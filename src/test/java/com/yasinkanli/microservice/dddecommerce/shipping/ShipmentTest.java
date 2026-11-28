package com.yasinkanli.microservice.dddecommerce.shipping;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainException;
import com.yasinkanli.microservice.dddecommerce.shipping.domain.DeliveryAddress;
import com.yasinkanli.microservice.dddecommerce.shipping.domain.Shipment;
import com.yasinkanli.microservice.dddecommerce.shipping.domain.ShipmentStatus;
import com.yasinkanli.microservice.dddecommerce.shipping.domain.TrackingNumber;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ShipmentTest {

  private Shipment yeniGonderi() {
    return Shipment.create(UUID.randomUUID(),
        new DeliveryAddress("Yasin Kanlı", "İstanbul", "Kadıköy", "Moda Cad. No:1", "34710"));
  }

  @Test
  void gonderiKargoyaVerilipTeslimEdilir() {
    Shipment shipment = yeniGonderi();

    shipment.dispatch(TrackingNumber.generate());
    shipment.deliver();

    assertThat(shipment.status()).isEqualTo(ShipmentStatus.DELIVERED);
    assertThat(shipment.pullDomainEvents()).extracting(event -> event.getClass().getSimpleName())
        .containsExactly("Dispatched", "Delivered");
  }

  @Test
  void kargoyaVerilmedenTeslimEdilemez() {
    assertThatThrownBy(() -> yeniGonderi().deliver())
        .isInstanceOf(DomainException.class)
        .hasMessageContaining("Sadece kargodaki gönderi teslim edilebilir");
  }

  @Test
  void kargodakiGonderiIptalEdilemez() {
    Shipment shipment = yeniGonderi();
    shipment.dispatch(TrackingNumber.generate());

    assertThatThrownBy(() -> shipment.cancel("vazgeçti"))
        .isInstanceOf(DomainException.class)
        .hasMessageContaining("Kargoya verilmiş gönderi iptal edilemez");
  }

  @Test
  void uretilenTakipNumarasiFormataUyar() {
    assertThat(TrackingNumber.generate().value()).matches("TR\\d{10}");
  }

  @Test
  void hazirlanmisGonderiIptalEdilebilir() {
    Shipment shipment = yeniGonderi();
    shipment.cancel("Sipariş iptal edildi");

    assertThat(shipment.status()).isEqualTo(ShipmentStatus.CANCELLED);
  }
}
