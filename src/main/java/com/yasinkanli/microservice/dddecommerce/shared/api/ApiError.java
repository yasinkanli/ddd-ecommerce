package com.yasinkanli.microservice.dddecommerce.shared.api;

public record ApiError(int status, String title, String detail) {
}
