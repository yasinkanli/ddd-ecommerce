package com.yasinkanli.microservice.dddecommerce.shared.infrastructure.messaging;

import java.nio.charset.StandardCharsets;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class KafkaEventSender {

  private static final Logger log = LoggerFactory.getLogger(KafkaEventSender.class);

  private final KafkaTemplate<String, String> kafkaTemplate;
  private final JsonMapper jsonMapper;

  public KafkaEventSender(KafkaTemplate<String, String> kafkaTemplate, JsonMapper jsonMapper) {
    this.kafkaTemplate = kafkaTemplate;
    this.jsonMapper = jsonMapper;
  }

  public void send(String topic, String key, String eventType, Object payload) {
    ProducerRecord<String, String> record = new ProducerRecord<>(topic, key, jsonMapper.writeValueAsString(payload));
    record.headers().add(EventHeaders.EVENT_TYPE, eventType.getBytes(StandardCharsets.UTF_8));
    kafkaTemplate.send(record).whenComplete((result, error) -> {
      if (error != null) {
        log.error("Event gönderilemedi: topic={} tip={} key={}", topic, eventType, key, error);
      } else {
        log.info("Event yayınlandı: topic={} tip={} key={}", topic, eventType, key);
      }
    });
  }
}
