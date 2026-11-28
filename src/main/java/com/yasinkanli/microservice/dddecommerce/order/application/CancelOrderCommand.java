package com.yasinkanli.microservice.dddecommerce.order.application;

public record CancelOrderCommand(String orderId, String reason) {
}
