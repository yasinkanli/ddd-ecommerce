package com.yasinkanli.microservice.dddecommerce.inventory.api;

import com.yasinkanli.microservice.dddecommerce.inventory.api.dto.RestockRequest;
import com.yasinkanli.microservice.dddecommerce.inventory.application.InventoryService;
import com.yasinkanli.microservice.dddecommerce.inventory.application.StockItemView;
import com.yasinkanli.microservice.dddecommerce.inventory.domain.Sku;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory")
class InventoryController {

  private final InventoryService inventory;

  InventoryController(InventoryService inventory) {
    this.inventory = inventory;
  }

  @GetMapping("/{sku}")
  StockItemView get(@PathVariable String sku) {
    return inventory.getStock(new Sku(sku));
  }

  @PostMapping("/{sku}/restock")
  StockItemView restock(@PathVariable String sku, @RequestBody RestockRequest request) {
    return inventory.receiveStock(new Sku(sku), request.quantity());
  }
}
