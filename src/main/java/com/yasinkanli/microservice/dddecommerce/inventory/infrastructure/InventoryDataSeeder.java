package com.yasinkanli.microservice.dddecommerce.inventory.infrastructure;

import com.yasinkanli.microservice.dddecommerce.inventory.application.InventoryService;
import com.yasinkanli.microservice.dddecommerce.inventory.domain.Sku;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
class InventoryDataSeeder implements ApplicationRunner {

  private final InventoryService inventory;

  InventoryDataSeeder(InventoryService inventory) {
    this.inventory = inventory;
  }

  @Override
  public void run(ApplicationArguments args) {
    inventory.receiveStock(new Sku("KLAVYE-001"), 50);
    inventory.receiveStock(new Sku("MOUSE-001"), 50);
    inventory.receiveStock(new Sku("MONITOR-001"), 3);
  }
}
