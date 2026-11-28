package com.yasinkanli.microservice.dddecommerce.order.application;

import java.math.BigDecimal;
import java.util.List;

public record PlaceOrderCommand(String customerId, Address shippingAddress, List<Item> items) {

  public record Address(String recipientName, String city, String district, String addressLine,
                        String postalCode) {
  }

  public record Item(String productId, String productName, int quantity, BigDecimal unitPrice) {
  }
}
