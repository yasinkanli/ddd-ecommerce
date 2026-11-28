package com.yasinkanli.microservice.dddecommerce.shipping.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.AggregateRoot;
import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainException;
import java.time.Instant;
import java.util.UUID;

public class Shipment extends AggregateRoot<ShipmentId> {

  private final UUID orderId;
  private final DeliveryAddress address;
  private final Instant createdAt = Instant.now();
  private ShipmentStatus status = ShipmentStatus.CREATED;
  private TrackingNumber trackingNumber;

  private Shipment(ShipmentId id, UUID orderId, DeliveryAddress address) {
    super(id);
    this.orderId = orderId;
    this.address = address;
  }

  public static Shipment create(UUID orderId, DeliveryAddress address) {
    return new Shipment(ShipmentId.generate(), orderId, address);
  }

  public void dispatch(TrackingNumber trackingNumber) {
    requireStatus(ShipmentStatus.CREATED, "Sadece hazırlanmış gönderi kargoya verilebilir");
    this.trackingNumber = trackingNumber;
    status = ShipmentStatus.DISPATCHED;
    registerEvent(new ShipmentEvent.Dispatched(id(), orderId, trackingNumber, Instant.now()));
  }

  public void deliver() {
    requireStatus(ShipmentStatus.DISPATCHED, "Sadece kargodaki gönderi teslim edilebilir");
    status = ShipmentStatus.DELIVERED;
    registerEvent(new ShipmentEvent.Delivered(id(), orderId, Instant.now()));
  }

  public void cancel(String reason) {
    requireStatus(ShipmentStatus.CREATED, "Kargoya verilmiş gönderi iptal edilemez");
    status = ShipmentStatus.CANCELLED;
  }

  public UUID orderId() {
    return orderId;
  }

  public DeliveryAddress address() {
    return address;
  }

  public ShipmentStatus status() {
    return status;
  }

  public TrackingNumber trackingNumber() {
    return trackingNumber;
  }

  public Instant createdAt() {
    return createdAt;
  }

  private void requireStatus(ShipmentStatus expected, String message) {
    if (status != expected) {
      throw new DomainException(message + ". Mevcut durum: " + status);
    }
  }
}
