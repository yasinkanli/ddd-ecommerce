package com.yasinkanli.microservice.dddecommerce.order.api.dto;

import java.util.List;

public record PlaceOrderRequest(String customerId, AddressRequest shippingAddress, List<ItemRequest> items) {
}
