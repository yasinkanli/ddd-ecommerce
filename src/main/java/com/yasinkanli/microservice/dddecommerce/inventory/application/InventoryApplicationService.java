package com.yasinkanli.microservice.dddecommerce.inventory.application;

import com.yasinkanli.microservice.dddecommerce.inventory.domain.InventoryEvent;
import com.yasinkanli.microservice.dddecommerce.inventory.domain.Sku;
import com.yasinkanli.microservice.dddecommerce.inventory.domain.StockItem;
import com.yasinkanli.microservice.dddecommerce.inventory.domain.StockItemRepository;
import com.yasinkanli.microservice.dddecommerce.shared.application.RetryLaterException;
import com.yasinkanli.microservice.dddecommerce.shared.domain.AggregateNotFoundException;
import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import org.springframework.stereotype.Service;

@Service
public class InventoryApplicationService implements InventoryService {

  private final StockItemRepository stockItems;
  private final ReservationRequestRepository requests;
  private final InventoryEventPublisher publisher;

  public InventoryApplicationService(StockItemRepository stockItems, ReservationRequestRepository requests,
                                     InventoryEventPublisher publisher) {
    this.stockItems = stockItems;
    this.requests = requests;
    this.publisher = publisher;
  }

  @Override
  public StockItemView receiveStock(Sku sku, int quantity) {
    StockItem item = stockItems.findBySku(sku).orElseGet(() -> StockItem.create(sku));
    item.restock(quantity);
    stockItems.save(item);
    return StockItemView.from(item);
  }

  @Override
  public StockItemView getStock(Sku sku) {
    return stockItems.findBySku(sku).map(StockItemView::from)
        .orElseThrow(() -> new AggregateNotFoundException("Stok kaydı", sku.value()));
  }

  @Override
  public void onOrderPlaced(UUID orderId, List<ReservationRequest.Line> lines) {
    requests.save(new ReservationRequest(orderId, lines));
  }

  @Override
  public void onPaymentCompleted(UUID orderId) {
    ReservationRequest request = requests.findByOrderId(orderId)
        .orElseThrow(() -> new RetryLaterException("Rezervasyon talebi henüz gelmedi: " + orderId));

    List<StockItem> reserved = new ArrayList<>();
    try {
      for (ReservationRequest.Line line : request.lines()) {
        StockItem item = stockItems.findBySku(line.sku())
            .orElseThrow(() -> new DomainException("Stokta böyle bir ürün yok: " + line.sku().value()));
        item.reserve(orderId, line.quantity());
        stockItems.save(item);
        reserved.add(item);
      }
    } catch (DomainException exception) {
      reserved.forEach(item -> {
        item.release(orderId);
        stockItems.save(item);
      });
      publisher.publish(List.of(new InventoryEvent.OrderStockReservationFailed(orderId, exception.getMessage(), Instant.now())));
      return;
    }
    publisher.publish(List.of(new InventoryEvent.OrderStockReserved(orderId, Instant.now())));
  }

  @Override
  public void onOrderCancelled(UUID orderId) {
    forEachItemOf(orderId, item -> item.release(orderId));
  }

  @Override
  public void onShipmentDispatched(UUID orderId) {
    forEachItemOf(orderId, item -> item.confirmShipment(orderId));
  }

  private void forEachItemOf(UUID orderId, Consumer<StockItem> action) {
    requests.findByOrderId(orderId).ifPresent(request -> request.lines().forEach(line ->
        stockItems.findBySku(line.sku()).ifPresent(item -> {
          action.accept(item);
          stockItems.save(item);
        })));
  }
}
