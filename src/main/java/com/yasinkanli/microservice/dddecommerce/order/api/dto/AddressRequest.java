package com.yasinkanli.microservice.dddecommerce.order.api.dto;

public record AddressRequest(String recipientName, String city, String district, String addressLine,
                             String postalCode) {
}
