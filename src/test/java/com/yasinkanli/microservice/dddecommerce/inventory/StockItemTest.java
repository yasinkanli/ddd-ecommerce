package com.yasinkanli.microservice.dddecommerce.inventory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.yasinkanli.microservice.dddecommerce.inventory.domain.InsufficientStockException;
import com.yasinkanli.microservice.dddecommerce.inventory.domain.Sku;
import com.yasinkanli.microservice.dddecommerce.inventory.domain.StockItem;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class StockItemTest {

  private StockItem stokluUrun(int adet) {
    StockItem item = StockItem.create(new Sku("klavye-001"));
    item.restock(adet);
    return item;
  }

  @Test
  void skuBuyukHarfeCevrilir() {
    assertThat(new Sku("klavye-001").value()).isEqualTo("KLAVYE-001");
  }

  @Test
  void rezervasyonKullanilabilirStoguAzaltir() {
    StockItem item = stokluUrun(10);

    item.reserve(UUID.randomUUID(), 4);

    assertThat(item.onHand()).isEqualTo(10);
    assertThat(item.reserved()).isEqualTo(4);
    assertThat(item.available()).isEqualTo(6);
  }

  @Test
  void kullanilabilirStoktanFazlasiRezerveEdilemez() {
    StockItem item = stokluUrun(3);
    item.reserve(UUID.randomUUID(), 2);

    assertThatThrownBy(() -> item.reserve(UUID.randomUUID(), 2))
        .isInstanceOf(InsufficientStockException.class)
        .hasMessage("Yetersiz stok: KLAVYE-001 için 2 adet istendi, 1 adet mevcut");
  }

  @Test
  void ayniSiparisinRezervasyonuIdempotenttir() {
    StockItem item = stokluUrun(10);
    UUID orderId = UUID.randomUUID();

    item.reserve(orderId, 4);
    item.reserve(orderId, 4);

    assertThat(item.reserved()).isEqualTo(4);
  }

  @Test
  void rezervasyonBirakilinceStokGeriGelir() {
    StockItem item = stokluUrun(10);
    UUID orderId = UUID.randomUUID();
    item.reserve(orderId, 4);

    item.release(orderId);

    assertThat(item.available()).isEqualTo(10);
  }

  @Test
  void kargoyaCikinceFizikiStokDuser() {
    StockItem item = stokluUrun(10);
    UUID orderId = UUID.randomUUID();
    item.reserve(orderId, 4);

    item.confirmShipment(orderId);

    assertThat(item.onHand()).isEqualTo(6);
    assertThat(item.reserved()).isZero();
  }
}
