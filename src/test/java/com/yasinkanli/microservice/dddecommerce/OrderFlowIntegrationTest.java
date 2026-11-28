package com.yasinkanli.microservice.dddecommerce;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.yasinkanli.microservice.dddecommerce.inventory.application.InventoryService;
import com.yasinkanli.microservice.dddecommerce.inventory.application.StockItemView;
import com.yasinkanli.microservice.dddecommerce.inventory.domain.Sku;
import com.yasinkanli.microservice.dddecommerce.order.api.dto.AddressRequest;
import com.yasinkanli.microservice.dddecommerce.order.api.dto.CancelRequest;
import com.yasinkanli.microservice.dddecommerce.order.api.dto.ItemRequest;
import com.yasinkanli.microservice.dddecommerce.order.api.dto.PlaceOrderRequest;
import com.yasinkanli.microservice.dddecommerce.order.application.OrderService;
import com.yasinkanli.microservice.dddecommerce.order.application.OrderView;
import com.yasinkanli.microservice.dddecommerce.order.domain.OrderId;
import com.yasinkanli.microservice.dddecommerce.payment.application.PaymentService;
import com.yasinkanli.microservice.dddecommerce.shipping.application.ShippingService;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;

@SpringBootTest(properties = "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}")
@EmbeddedKafka(partitions = 1)
class OrderFlowIntegrationTest {

  private static final Duration TIMEOUT = Duration.ofSeconds(30);

  @Autowired
  OrderService orders;
  @Autowired
  PaymentService payments;
  @Autowired
  InventoryService inventory;
  @Autowired
  ShippingService shipping;

  @Test
  void mutluYol_siparisOdemeStokKargoTeslimat() {
    OrderId orderId = orders.placeOrder(command("KLAVYE-001", 2, "500.00"));
    UUID orderUuid = orderId.value();

    await().atMost(TIMEOUT).untilAsserted(() -> assertThat(status(orderId)).isEqualTo("PAID"));
    assertThat(payments.getByOrderId(orderUuid).status()).isEqualTo("COMPLETED");

    await().atMost(TIMEOUT).ignoreExceptions().untilAsserted(() ->
        assertThat(shipping.getByOrderId(orderUuid).status()).isEqualTo("CREATED"));
    assertThat(stock("KLAVYE-001").reserved()).isEqualTo(2);

    shipping.dispatch(orderUuid);
    await().atMost(TIMEOUT).untilAsserted(() -> assertThat(status(orderId)).isEqualTo("SHIPPED"));
    assertThat(orders.getOrder(orderId).trackingNumber()).matches("TR\\d{10}");
    await().atMost(TIMEOUT).untilAsserted(() -> assertThat(stock("KLAVYE-001").reserved()).isZero());
    assertThat(stock("KLAVYE-001").onHand()).isEqualTo(48);

    shipping.deliver(orderUuid);
    await().atMost(TIMEOUT).untilAsserted(() -> assertThat(status(orderId)).isEqualTo("DELIVERED"));
  }

  @Test
  void odemeBasarisizsaSiparisIptalOlurVeStokAyrilmaz() {
    OrderId orderId = orders.placeOrder(command("MOUSE-001", 1, "60000.00"));

    await().atMost(TIMEOUT).untilAsserted(() -> assertThat(status(orderId)).isEqualTo("CANCELLED"));
    assertThat(orders.getOrder(orderId).cancellationReason()).isEqualTo("Ödeme alınamadı: Kart limiti yetersiz");
    assertThat(payments.getByOrderId(orderId.value()).status()).isEqualTo("FAILED");
  }

  @Test
  void stokYetersizseOdemeIadeEdilirVeSiparisIptalOlur() {
    OrderId orderId = orders.placeOrder(command("MONITOR-001", 5, "1000.00"));

    await().atMost(TIMEOUT).untilAsserted(() -> assertThat(status(orderId)).isEqualTo("CANCELLED"));
    assertThat(orders.getOrder(orderId).cancellationReason()).startsWith("Yetersiz stok: MONITOR-001");
    assertThat(payments.getByOrderId(orderId.value()).status()).isEqualTo("REFUNDED");
    assertThat(stock("MONITOR-001").reserved()).isZero();
  }

  @Test
  void musteriIptalEderseOdemeIadeEdilirVeStokBirakilir() {
    OrderId orderId = orders.placeOrder(command("MOUSE-001", 2, "300.00"));
    UUID orderUuid = orderId.value();
    await().atMost(TIMEOUT).ignoreExceptions().untilAsserted(() ->
        assertThat(shipping.getByOrderId(orderUuid).status()).isEqualTo("CREATED"));

    orders.cancelOrder(orderId.toString(), new CancelRequest("Vazgeçtim"));

    await().atMost(TIMEOUT).untilAsserted(() ->
        assertThat(payments.getByOrderId(orderUuid).status()).isEqualTo("REFUNDED"));
    await().atMost(TIMEOUT).untilAsserted(() ->
        assertThat(shipping.getByOrderId(orderUuid).status()).isEqualTo("CANCELLED"));
    assertThat(status(orderId)).isEqualTo("CANCELLED");
    assertThat(orders.getOrder(orderId).cancellationReason()).isEqualTo("Vazgeçtim");
  }

  private PlaceOrderRequest command(String productId, int quantity, String unitPrice) {
    return new PlaceOrderRequest("musteri-1",
        new AddressRequest("Yasin Kanlı", "İstanbul", "Kadıköy", "Moda Cad. No:1", "34710"),
        List.of(new ItemRequest(productId, productId + " ürünü", quantity, new BigDecimal(unitPrice))));
  }

  private String status(OrderId orderId) {
    OrderView view = orders.getOrder(orderId);
    return view.status();
  }

  private StockItemView stock(String sku) {
    return inventory.getStock(new Sku(sku));
  }
}
