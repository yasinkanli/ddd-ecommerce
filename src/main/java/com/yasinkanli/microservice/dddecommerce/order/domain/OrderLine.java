package com.yasinkanli.microservice.dddecommerce.order.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.Entity;
import com.yasinkanli.microservice.dddecommerce.shared.domain.Money;

public class OrderLine extends Entity<Integer> {

  private final ProductId productId;
  private final String productName;
  private final Money unitPrice;
  private int quantity;

  OrderLine(int lineNo, ProductId productId, String productName, int quantity, Money unitPrice) {
    super(lineNo);
    this.productId = productId;
    this.productName = productName;
    this.quantity = quantity;
    this.unitPrice = unitPrice;
  }

  void increaseQuantity(int extra) {
    this.quantity += extra;
  }

  public ProductId productId() {
    return productId;
  }

  public String productName() {
    return productName;
  }

  public int quantity() {
    return quantity;
  }

  public Money unitPrice() {
    return unitPrice;
  }

  public Money total() {
    return unitPrice.times(quantity);
  }
}
