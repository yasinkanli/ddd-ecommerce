package com.yasinkanli.microservice.dddecommerce.shipping.application;

import com.yasinkanli.microservice.dddecommerce.shipping.domain.DeliveryAddress;
import java.util.UUID;

public record DeliveryRequest(UUID orderId, DeliveryAddress address) {
}
