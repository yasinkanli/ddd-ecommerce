package com.yasinkanli.microservice.dddecommerce.order.application;

import com.yasinkanli.microservice.dddecommerce.order.api.dto.AddressRequest;
import com.yasinkanli.microservice.dddecommerce.order.api.dto.CancelRequest;
import com.yasinkanli.microservice.dddecommerce.order.api.dto.PlaceOrderRequest;
import com.yasinkanli.microservice.dddecommerce.order.domain.CustomerId;
import com.yasinkanli.microservice.dddecommerce.order.domain.Order;
import com.yasinkanli.microservice.dddecommerce.order.domain.OrderId;
import com.yasinkanli.microservice.dddecommerce.order.domain.OrderRepository;
import com.yasinkanli.microservice.dddecommerce.order.domain.ProductId;
import com.yasinkanli.microservice.dddecommerce.order.domain.ShippingAddress;
import com.yasinkanli.microservice.dddecommerce.shared.domain.AggregateNotFoundException;
import com.yasinkanli.microservice.dddecommerce.shared.domain.Money;
import org.springframework.stereotype.Component;

@Component
public class OrderCommandHandler {

  private static final String VARSAYILAN_IPTAL_SEBEBI = "Müşteri talebiyle iptal edildi";

  private final OrderRepository orders;
  private final OrderEventPublisher publisher;

  public OrderCommandHandler(OrderRepository orders, OrderEventPublisher publisher) {
    this.orders = orders;
    this.publisher = publisher;
  }

  public OrderId handle(PlaceOrderRequest request) {
    PlaceOrderCommand command = toCommand(request);

    PlaceOrderCommand.Address address = command.shippingAddress();
    Order order = Order.draft(new CustomerId(command.customerId()),
        new ShippingAddress(address.recipientName(), address.city(), address.district(), address.addressLine(),
            address.postalCode()));
    command.items().forEach(item -> order.addLine(new ProductId(item.productId()), item.productName(),
        item.quantity(), Money.tl(item.unitPrice())));
    order.place();

    saveAndPublish(order);
    return order.id();
  }

  public void handle(String orderId, CancelRequest request) {
    CancelOrderCommand command = toCommand(orderId, request);

    Order order = orders.findById(OrderId.of(command.orderId()))
        .orElseThrow(() -> new AggregateNotFoundException("Sipariş", command.orderId()));
    order.cancel(command.reason() == null || command.reason().isBlank() ? VARSAYILAN_IPTAL_SEBEBI : command.reason());

    saveAndPublish(order);
  }

  private PlaceOrderCommand toCommand(PlaceOrderRequest request) {
    AddressRequest address = request.shippingAddress();
    return new PlaceOrderCommand(request.customerId(),
        new PlaceOrderCommand.Address(address.recipientName(), address.city(), address.district(),
            address.addressLine(), address.postalCode()),
        request.items().stream()
            .map(item -> new PlaceOrderCommand.Item(item.productId(), item.productName(), item.quantity(),
                item.unitPrice()))
            .toList());
  }

  private CancelOrderCommand toCommand(String orderId, CancelRequest request) {
    return new CancelOrderCommand(orderId, request == null ? null : request.reason());
  }

  private void saveAndPublish(Order order) {
    orders.save(order);
    publisher.publish(order.pullDomainEvents());
  }
}
