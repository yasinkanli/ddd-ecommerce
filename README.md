# DDD E-Ticaret Örneği

Domain Driven Design kavramlarını (Evans'ın *Domain-Driven Design* kitabı, Fowler'ın yazıları ve Vernon'un aggregate tasarım kuralları) kodda göstermek için yazılmış örnek proje.
Spring Boot 4 + Kafka. Context'ler birbirini **hiç doğrudan çağırmaz**, sadece Kafka event'leriyle konuşur (choreography).

## Akış

```
Order ──OrderPlaced──▶ Payment ──PaymentCompleted──▶ Inventory ──StockReserved──▶ Shipping
  ▲                       │                              │                           │
  │◀── PaymentFailed ─────┘                              │                           │
  │◀── PaymentRefunded ◀── (iade) ◀── StockReservationFailed                         │
  │◀──────────────── ShipmentDispatched / ShipmentDelivered ─────────────────────────┘
```

| Senaryo | Ne olur |
|---|---|
| Mutlu yol | PLACED → PAID → (stok ayrılır, gönderi hazırlanır) → SHIPPED → DELIVERED |
| Ödeme başarısız | Payment `PaymentFailed` atar, sipariş iptal olur |
| Stok yetersiz | Inventory `StockReservationFailed` atar, Payment parayı iade eder, sipariş iptal olur (saga telafisi) |
| Müşteri iptali | `OrderCancelled` → ödeme iade, stok bırakılır, gönderi iptal |

## DDD kavramları nerede?

| Kavram | Örnek |
|---|---|
| **Bounded context** | `order`, `payment`, `inventory`, `shipping` paketleri. Her biri kendi modeline, repository'sine ve consumer group'una sahip |
| **Ubiquitous language** | Order'da `ProductId`, Inventory'de `Sku`; Order'da `ShippingAddress`, Shipping'de `DeliveryAddress`. Aynı kelime ≠ aynı sınıf |
| **Aggregate root** | `Order`, `Payment`, `StockItem`, `Shipment` |
| **Aggregate içi entity** | `OrderLine` ve `StockReservation`. Package-private constructor/sınıf, repository'si yok, sadece root üzerinden erişilir |
| **Value object** | `Money`, `ShippingAddress`, `DeliveryAddress`, `TrackingNumber`, `Sku`, typed id'ler (record, immutable) |
| **Invariant** | `Order` (en az 1 kalem, durum geçişleri), `StockItem` (kullanılabilir stok ≥ 0) |
| **Domain event** | `OrderEvent`, `PaymentEvent`, `InventoryEvent`, `ShipmentEvent` (sealed). Root biriktirir, application service yayınlar |
| **Integration event** | `*Messages` sınıfları: Kafka'ya giden sözleşme. Domain event'ten ayrı, hepsi dışarı çıkmaz |
| **Repository** | Arayüz domain'de, in-memory implementasyon infrastructure'da. Aggregate root başına bir tane |
| **Domain service / port** | `PaymentGateway` |
| **Application service + inbound port** | `*Service` arayüzü (controller ve listener buna bağlanır), `*ApplicationService` implementasyonu: yükle → aggregate metodunu çağır → kaydet → yayınla. İş kuralı yok |
| **Anti-corruption layer** | Her context'in `*InboundMessages` + listener'ı: dışarıdaki mesaj kendi modeline çevrilir, başka context'in sınıfı import edilmez |
| **Shared kernel** | `shared.domain` (Money, base sınıflar). Bilerek küçük tutuldu |
| **Eventual consistency** | Aggregate'ler arası tutarlılık event'lerle; bir transaction'da tek aggregate |
| **Saga / telafi** | `InventoryService.onPaymentCompleted` + `PaymentService.refundForOrder` |

Katman yapısı (her context'te aynı): `domain` (saf Java, Spring yok) → `application` → `infrastructure` (Kafka, repo) / `api` (REST).

## Çalıştırma

```bash
docker compose up -d          # Kafka (KRaft, localhost:9092)
./mvnw spring-boot:run
```

```bash
# Sipariş ver (başlangıç stoğu: KLAVYE-001=50, MOUSE-001=50, MONITOR-001=3)
curl -s -X POST localhost:8080/api/orders -H 'Content-Type: application/json' -d '{
  "customerId": "musteri-1",
  "shippingAddress": {"recipientName":"Yasin Kanlı","city":"İstanbul","district":"Kadıköy","addressLine":"Moda Cad. No:1","postalCode":"34710"},
  "items": [{"productId":"KLAVYE-001","productName":"Mekanik Klavye","quantity":2,"unitPrice":500.00}]
}'

curl -s localhost:8080/api/orders/{orderId}                 # PAID olmuş olmalı
curl -s localhost:8080/api/payments/orders/{orderId}
curl -s localhost:8080/api/inventory/KLAVYE-001             # reserved=2
curl -s localhost:8080/api/shipments/orders/{orderId}       # CREATED

# Kargo firmasının adımlarını biz tetikliyoruz
curl -s -X POST localhost:8080/api/shipments/orders/{orderId}/dispatch
curl -s -X POST localhost:8080/api/shipments/orders/{orderId}/deliver

curl -s -X POST localhost:8080/api/orders/{orderId}/cancel -H 'Content-Type: application/json' -d '{"reason":"Vazgeçtim"}'
```

Hata akışları: toplam tutarı 50.000 TL üstü sipariş ödemede reddedilir (`FakePaymentGateway`), `MONITOR-001`'den 3'ten fazla sipariş stok yetersizliğine düşer.

## Testler

```bash
./mvnw test
```

- Domain unit testleri (Spring'siz, aggregate invariant'ları)
- `OrderFlowIntegrationTest`: embedded Kafka ile dört senaryonun tamamı

## Bilinen basitleştirmeler

- Repository'ler in-memory (gerçekte her context kendi DB şemasıyla JPA/Postgres kullanırdı). Concurrency için optimistic locking yok.
- Kaydet + yayınla dual-write: prod'da transactional outbox gerekir.
- Fiyat client'tan geliyor; gerçekte Catalog context'inden gelir.
- Consumer'larda dead letter topic yok, 10 retry sonrası loglayıp atlıyor.
- Ödeme sürerken gelen müşteri iptali gibi yarış durumları (race) ele alınmadı.
