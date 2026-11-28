package com.yasinkanli.microservice.dddecommerce.shipping.api;

import com.yasinkanli.microservice.dddecommerce.shipping.application.ShipmentView;
import com.yasinkanli.microservice.dddecommerce.shipping.application.ShippingService;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shipments/orders/{orderId}")
class ShipmentController {

  private final ShippingService shipping;

  ShipmentController(ShippingService shipping) {
    this.shipping = shipping;
  }

  @GetMapping
  ShipmentView get(@PathVariable UUID orderId) {
    return shipping.getByOrderId(orderId);
  }

  @PostMapping("/dispatch")
  ShipmentView dispatch(@PathVariable UUID orderId) {
    return shipping.dispatch(orderId);
  }

  @PostMapping("/deliver")
  ShipmentView deliver(@PathVariable UUID orderId) {
    return shipping.deliver(orderId);
  }
}
