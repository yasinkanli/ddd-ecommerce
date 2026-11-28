package com.yasinkanli.microservice.dddecommerce.shipping.application;

import com.yasinkanli.microservice.dddecommerce.shared.application.RetryLaterException;
import com.yasinkanli.microservice.dddecommerce.shared.domain.AggregateNotFoundException;
import com.yasinkanli.microservice.dddecommerce.shipping.domain.DeliveryAddress;
import com.yasinkanli.microservice.dddecommerce.shipping.domain.Shipment;
import com.yasinkanli.microservice.dddecommerce.shipping.domain.ShipmentRepository;
import com.yasinkanli.microservice.dddecommerce.shipping.domain.TrackingNumber;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ShippingApplicationService implements ShippingService {

  private static final Logger log = LoggerFactory.getLogger(ShippingApplicationService.class);

  private final ShipmentRepository shipments;
  private final DeliveryRequestRepository requests;
  private final ShippingEventPublisher publisher;

  public ShippingApplicationService(ShipmentRepository shipments, DeliveryRequestRepository requests,
                                    ShippingEventPublisher publisher) {
    this.shipments = shipments;
    this.requests = requests;
    this.publisher = publisher;
  }

  @Override
  public void onOrderPlaced(UUID orderId, DeliveryAddress address) {
    requests.save(new DeliveryRequest(orderId, address));
  }

  @Override
  public void onStockReserved(UUID orderId) {
    if (shipments.findByOrderId(orderId).isPresent()) {
      log.info("[shipping] Bu sipariş için gönderi zaten var, atlanıyor: {}", orderId);
      return;
    }
    DeliveryRequest request = requests.findByOrderId(orderId)
        .orElseThrow(() -> new RetryLaterException("Teslimat bilgisi henüz gelmedi: " + orderId));
    saveAndPublish(Shipment.create(orderId, request.address()));
  }

  @Override
  public void onOrderCancelled(UUID orderId, String reason) {
    shipments.findByOrderId(orderId).ifPresent(shipment -> {
      shipment.cancel(reason);
      saveAndPublish(shipment);
    });
  }

  @Override
  public ShipmentView dispatch(UUID orderId) {
    Shipment shipment = load(orderId);
    shipment.dispatch(TrackingNumber.generate());
    saveAndPublish(shipment);
    return ShipmentView.from(shipment);
  }

  @Override
  public ShipmentView deliver(UUID orderId) {
    Shipment shipment = load(orderId);
    shipment.deliver();
    saveAndPublish(shipment);
    return ShipmentView.from(shipment);
  }

  @Override
  public ShipmentView getByOrderId(UUID orderId) {
    return ShipmentView.from(load(orderId));
  }

  private Shipment load(UUID orderId) {
    return shipments.findByOrderId(orderId).orElseThrow(() -> new AggregateNotFoundException("Gönderi", orderId));
  }

  private void saveAndPublish(Shipment shipment) {
    shipments.save(shipment);
    publisher.publish(shipment.pullDomainEvents());
  }
}
