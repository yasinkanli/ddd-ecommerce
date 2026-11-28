package com.yasinkanli.microservice.dddecommerce.order.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.AggregateRoot;
import com.yasinkanli.microservice.dddecommerce.shared.domain.Assert;
import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainException;
import com.yasinkanli.microservice.dddecommerce.shared.domain.Money;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order extends AggregateRoot<OrderId> {

  private final CustomerId customerId;
  private final ShippingAddress shippingAddress;
  private final List<OrderLine> lines = new ArrayList<>();
  private final Instant createdAt = Instant.now();
  private OrderStatus status = OrderStatus.DRAFT;
  private String trackingNumber;
  private String cancellationReason;

  private Order(OrderId id, CustomerId customerId, ShippingAddress shippingAddress) {
    super(id);
    this.customerId = customerId;
    this.shippingAddress = shippingAddress;
  }

  public static Order draft(CustomerId customerId, ShippingAddress shippingAddress) {
    return new Order(OrderId.generate(), customerId, shippingAddress);
  }

  public void addLine(ProductId productId, String productName, int quantity, Money unitPrice) {
    requireStatus(OrderStatus.DRAFT, "Sipariş verildikten sonra ürün eklenemez");
    Assert.positive(quantity, "Adet");

    lines.stream().filter(line -> line.productId().equals(productId)).findFirst().ifPresentOrElse(
        line -> line.increaseQuantity(quantity),
        () -> lines.add(new OrderLine(lines.size() + 1, productId, productName, quantity, unitPrice)));
  }

  public void place() {
    requireStatus(OrderStatus.DRAFT, "Bu sipariş zaten verilmiş");
    if (lines.isEmpty()) {
      throw new DomainException("Sipariş en az bir ürün içermelidir");
    }
    status = OrderStatus.PLACED;
    registerEvent(new OrderEvent.Placed(id(), customerId, total(), lines.stream()
        .map(line -> new OrderEvent.LineSnapshot(line.productId(), line.productName(), line.quantity(), line.unitPrice()))
        .toList(), shippingAddress, Instant.now()));
  }

  public void markPaid() {
    requireStatus(OrderStatus.PLACED, "Sadece ödeme bekleyen sipariş ödenmiş olarak işaretlenebilir");
    status = OrderStatus.PAID;
    registerEvent(new OrderEvent.Paid(id(), Instant.now()));
  }

  public void markShipped(String trackingNumber) {
    requireStatus(OrderStatus.PAID, "Sadece ödemesi alınmış sipariş kargolanabilir");
    this.trackingNumber = trackingNumber;
    status = OrderStatus.SHIPPED;
    registerEvent(new OrderEvent.Shipped(id(), trackingNumber, Instant.now()));
  }

  public void markDelivered() {
    requireStatus(OrderStatus.SHIPPED, "Sadece kargodaki sipariş teslim edilebilir");
    status = OrderStatus.DELIVERED;
    registerEvent(new OrderEvent.Delivered(id(), Instant.now()));
  }

  public void cancel(String reason) {
    if (status == OrderStatus.CANCELLED) {
      return;
    }
    if (status != OrderStatus.PLACED && status != OrderStatus.PAID) {
      throw new DomainException("Sadece kargoya verilmemiş siparişler iptal edilebilir. Mevcut durum: " + status);
    }
    status = OrderStatus.CANCELLED;
    cancellationReason = reason;
    registerEvent(new OrderEvent.Cancelled(id(), reason, Instant.now()));
  }

  public Money total() {
    return lines.stream().map(OrderLine::total).reduce(Money.zero(Money.TRY), Money::plus);
  }

  public List<OrderLine> lines() {
    return Collections.unmodifiableList(lines);
  }

  public CustomerId customerId() {
    return customerId;
  }

  public ShippingAddress shippingAddress() {
    return shippingAddress;
  }

  public OrderStatus status() {
    return status;
  }

  public String trackingNumber() {
    return trackingNumber;
  }

  public String cancellationReason() {
    return cancellationReason;
  }

  public Instant createdAt() {
    return createdAt;
  }

  private void requireStatus(OrderStatus expected, String message) {
    if (status != expected) {
      throw new DomainException(message + ". Mevcut durum: " + status);
    }
  }
}
