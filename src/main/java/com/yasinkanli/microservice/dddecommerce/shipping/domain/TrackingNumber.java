package com.yasinkanli.microservice.dddecommerce.shipping.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.Assert;
import java.util.concurrent.ThreadLocalRandom;

public record TrackingNumber(String value) {

  public TrackingNumber {
    value = Assert.notBlank(value, "Takip numarası");
  }

  public static TrackingNumber generate() {
    return new TrackingNumber("TR%010d".formatted(ThreadLocalRandom.current().nextLong(10_000_000_000L)));
  }
}
