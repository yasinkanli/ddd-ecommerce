package com.yasinkanli.microservice.dddecommerce.order.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.Assert;

public record ShippingAddress(String recipientName, String city, String district, String addressLine, String postalCode) {

  public ShippingAddress {
    recipientName = Assert.notBlank(recipientName, "Alıcı adı");
    city = Assert.notBlank(city, "Şehir");
    district = Assert.notBlank(district, "İlçe");
    addressLine = Assert.notBlank(addressLine, "Açık adres");
    postalCode = Assert.notBlank(postalCode, "Posta kodu");
  }
}
