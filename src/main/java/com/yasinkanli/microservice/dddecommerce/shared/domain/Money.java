package com.yasinkanli.microservice.dddecommerce.shared.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public record Money(BigDecimal amount, String currency) {

  public static final String TRY = "TRY";

  public Money {
    Assert.notNull(amount, "Tutar");
    currency = Assert.notBlank(currency, "Para birimi").toUpperCase(Locale.ROOT);
    if (amount.signum() < 0) {
      throw new DomainException("Tutar negatif olamaz");
    }
    amount = amount.setScale(2, RoundingMode.HALF_EVEN);
  }

  public static Money of(BigDecimal amount, String currencyCode) {
    return new Money(amount, currencyCode);
  }

  public static Money tl(BigDecimal amount) {
    return new Money(amount, TRY);
  }

  public static Money tl(String amount) {
    return tl(new BigDecimal(amount));
  }

  public static Money zero(String currency) {
    return new Money(BigDecimal.ZERO, currency);
  }

  public Money plus(Money other) {
    requireSameCurrency(other);
    return new Money(amount.add(other.amount), currency);
  }

  public Money times(int quantity) {
    return new Money(amount.multiply(BigDecimal.valueOf(quantity)), currency);
  }

  public boolean isGreaterThan(Money other) {
    requireSameCurrency(other);
    return amount.compareTo(other.amount) > 0;
  }

  private void requireSameCurrency(Money other) {
    if (!currency.equals(other.currency)) {
      throw new DomainException("Farklı para birimleri işleme alınamaz: %s - %s"
          .formatted(currency, other.currency));
    }
  }
}
