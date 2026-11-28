package com.yasinkanli.microservice.dddecommerce.order.api;

import com.yasinkanli.microservice.dddecommerce.order.api.dto.CancelRequest;
import com.yasinkanli.microservice.dddecommerce.order.api.dto.PlaceOrderRequest;
import com.yasinkanli.microservice.dddecommerce.order.application.OrderService;
import com.yasinkanli.microservice.dddecommerce.order.application.OrderView;
import com.yasinkanli.microservice.dddecommerce.order.domain.OrderId;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
class OrderController {

  private final OrderService orderService;

  OrderController(OrderService orderService) {
    this.orderService = orderService;
  }

  @PostMapping
  ResponseEntity<OrderView> placeOrder(@RequestBody PlaceOrderRequest request) {
    OrderId orderId = orderService.placeOrder(request);
    return ResponseEntity.created(URI.create("/api/orders/" + orderId)).body(orderService.getOrder(orderId));
  }

  @GetMapping("/{orderId}")
  OrderView getOrder(@PathVariable String orderId) {
    return orderService.getOrder(OrderId.of(orderId));
  }

  @PostMapping("/{orderId}/cancel")
  OrderView cancel(@PathVariable String orderId, @RequestBody(required = false) CancelRequest request) {
    orderService.cancelOrder(orderId, request);
    return orderService.getOrder(OrderId.of(orderId));
  }
}
