package com.yasinkanli.microservice.dddecommerce.payment.api;

import com.yasinkanli.microservice.dddecommerce.payment.application.PaymentService;
import com.yasinkanli.microservice.dddecommerce.payment.application.PaymentView;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
class PaymentController {

  private final PaymentService payments;

  PaymentController(PaymentService payments) {
    this.payments = payments;
  }

  @GetMapping("/orders/{orderId}")
  PaymentView getByOrderId(@PathVariable UUID orderId) {
    return payments.getByOrderId(orderId);
  }
}
