package com.yasinkanli.microservice.dddecommerce.order.api.dto;

import java.math.BigDecimal;

public record ItemRequest(String productId, String productName, int quantity, BigDecimal unitPrice) {
}
