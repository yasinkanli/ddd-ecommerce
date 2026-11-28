package com.yasinkanli.microservice.dddecommerce.shipping.infrastructure;

interface ShippingInboundMessages {

  record OrderPlaced(String orderId, Address shippingAddress) {
  }

  record Address(String recipientName, String city, String district, String addressLine, String postalCode) {
  }

  record OrderCancelled(String orderId, String reason) {
  }

  record StockReserved(String orderId) {
  }
}
