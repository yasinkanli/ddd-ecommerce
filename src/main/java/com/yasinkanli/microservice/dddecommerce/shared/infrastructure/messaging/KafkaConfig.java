package com.yasinkanli.microservice.dddecommerce.shared.infrastructure.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
class KafkaConfig {

  @Bean
  NewTopic orderEvents() {
    return TopicBuilder.name(Topics.ORDER_EVENTS).partitions(3).replicas(1).build();
  }

  @Bean
  NewTopic paymentEvents() {
    return TopicBuilder.name(Topics.PAYMENT_EVENTS).partitions(3).replicas(1).build();
  }

  @Bean
  NewTopic inventoryEvents() {
    return TopicBuilder.name(Topics.INVENTORY_EVENTS).partitions(3).replicas(1).build();
  }

  @Bean
  NewTopic shippingEvents() {
    return TopicBuilder.name(Topics.SHIPPING_EVENTS).partitions(3).replicas(1).build();
  }

  @Bean
  DefaultErrorHandler kafkaErrorHandler() {
    return new DefaultErrorHandler(new FixedBackOff(500L, 10L));
  }
}
