package com.yasinkanli.microservice.dddecommerce.payment.application;

import com.yasinkanli.microservice.dddecommerce.shared.domain.Money;
import java.util.UUID;

public interface PaymentService {

  void onOrderPlaced(UUID orderId, Money amount);

  void refundForOrder(UUID orderId, String reason);

  PaymentView getByOrderId(UUID orderId);
}
