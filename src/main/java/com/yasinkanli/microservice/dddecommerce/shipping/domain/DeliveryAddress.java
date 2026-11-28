package com.yasinkanli.microservice.dddecommerce.shipping.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.Assert;

public record DeliveryAddress(String recipientName, String city, String district, String addressLine,
                              String postalCode) {

  public DeliveryAddress {
    recipientName = Assert.notBlank(recipientName, "Alıcı adı");
    city = Assert.notBlank(city, "Şehir");
    district = Assert.notBlank(district, "İlçe");
    addressLine = Assert.notBlank(addressLine, "Açık adres");
    postalCode = Assert.notBlank(postalCode, "Posta kodu");
  }
}
