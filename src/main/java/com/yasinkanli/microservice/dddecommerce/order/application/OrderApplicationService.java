package com.yasinkanli.microservice.dddecommerce.order.application;

import com.yasinkanli.microservice.dddecommerce.order.api.dto.CancelRequest;
import com.yasinkanli.microservice.dddecommerce.order.api.dto.PlaceOrderRequest;
import com.yasinkanli.microservice.dddecommerce.order.domain.Order;
import com.yasinkanli.microservice.dddecommerce.order.domain.OrderId;
import com.yasinkanli.microservice.dddecommerce.order.domain.OrderRepository;
import com.yasinkanli.microservice.dddecommerce.shared.domain.AggregateNotFoundException;
import java.util.function.Consumer;
import org.springframework.stereotype.Service;

@Service
public class OrderApplicationService implements OrderService {

  private final OrderRepository orders;
  private final OrderEventPublisher publisher;
  private final OrderCommandHandler commandHandler;

  public OrderApplicationService(OrderRepository orders, OrderEventPublisher publisher,
                                 OrderCommandHandler commandHandler) {
    this.orders = orders;
    this.publisher = publisher;
    this.commandHandler = commandHandler;
  }

  @Override
  public OrderId placeOrder(PlaceOrderRequest request) {
    return commandHandler.handle(request);
  }

  @Override
  public void cancelOrder(String orderId, CancelRequest request) {
    commandHandler.handle(orderId, request);
  }

  @Override
  public OrderView getOrder(OrderId orderId) {
    return OrderView.from(load(orderId));
  }

  @Override
  public void onPaymentCompleted(OrderId orderId) {
    update(orderId, Order::markPaid);
  }

  @Override
  public void onPaymentFailed(OrderId orderId, String reason) {
    update(orderId, order -> order.cancel("Ödeme alınamadı: " + reason));
  }

  @Override
  public void onPaymentRefunded(OrderId orderId, String reason) {
    update(orderId, order -> order.cancel(reason));
  }

  @Override
  public void onShipmentDispatched(OrderId orderId, String trackingNumber) {
    update(orderId, order -> order.markShipped(trackingNumber));
  }

  @Override
  public void onShipmentDelivered(OrderId orderId) {
    update(orderId, Order::markDelivered);
  }

  private void update(OrderId orderId, Consumer<Order> action) {
    Order order = load(orderId);
    action.accept(order);
    saveAndPublish(order);
  }

  private Order load(OrderId orderId) {
    return orders.findById(orderId).orElseThrow(() -> new AggregateNotFoundException("Sipariş", orderId));
  }

  private void saveAndPublish(Order order) {
    orders.save(order);
    publisher.publish(order.pullDomainEvents());
  }
}
