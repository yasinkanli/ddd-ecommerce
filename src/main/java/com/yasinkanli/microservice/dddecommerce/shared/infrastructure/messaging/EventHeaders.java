package com.yasinkanli.microservice.dddecommerce.shared.infrastructure.messaging;

import java.nio.charset.StandardCharsets;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;

public final class EventHeaders {

  public static final String EVENT_TYPE = "eventType";

  private EventHeaders() {
  }

  public static String eventType(ConsumerRecord<?, ?> record) {
    Header header = record.headers().lastHeader(EVENT_TYPE);
    return header == null ? "" : new String(header.value(), StandardCharsets.UTF_8);
  }
}
