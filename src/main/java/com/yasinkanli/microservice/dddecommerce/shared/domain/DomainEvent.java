package com.yasinkanli.microservice.dddecommerce.shared.domain;

import java.time.Instant;

public interface DomainEvent {

  Instant occurredAt();
}
