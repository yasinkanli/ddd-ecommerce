package com.yasinkanli.microservice.dddecommerce.order.infrastructure;

import com.yasinkanli.microservice.dddecommerce.order.domain.Order;
import com.yasinkanli.microservice.dddecommerce.order.domain.OrderId;
import com.yasinkanli.microservice.dddecommerce.order.domain.OrderRepository;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
class InMemoryOrderRepository implements OrderRepository {

  private final Map<OrderId, Order> store = new ConcurrentHashMap<>();

  @Override
  public void save(Order order) {
    store.put(order.id(), order);
  }

  @Override
  public Optional<Order> findById(OrderId id) {
    return Optional.ofNullable(store.get(id));
  }
}
