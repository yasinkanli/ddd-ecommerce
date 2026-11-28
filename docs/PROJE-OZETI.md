# Proje Özeti

**ddd-ecommerce**, Domain Driven Design'ın taktik ve stratejik desenlerini çalışan bir e-ticaret senaryosu üzerinde gösteren örnek bir projedir.
Tek bir Spring Boot uygulaması içinde dört bounded context barındırır; context'ler birbirini doğrudan çağırmaz, yalnızca Kafka üzerinden event alışverişi yapar (choreography tabanlı saga).

| | |
|---|---|
| Dil / platform | Java 21, Spring Boot 4.1 |
| Mesajlaşma | Apache Kafka (lokalde `docker compose`, testte embedded Kafka) |
| Kalıcılık | In-memory repository'ler |
| Test | JUnit 5 + AssertJ (domain), `@SpringBootTest` + `@EmbeddedKafka` (uçtan uca akış) |

## Bounded context'ler

| Context | Aggregate root | Sorumluluk | Yayınladığı event'ler | Dinlediği event'ler |
|---|---|---|---|---|
| **order** | `Order` | Sipariş oluşturma, durum yaşam döngüsü, iptal | `OrderPlaced`, `OrderCancelled` | `PaymentCompleted`, `PaymentFailed`, `PaymentRefunded`, `ShipmentDispatched`, `ShipmentDelivered` |
| **payment** | `Payment` | Tahsilat ve iade (`PaymentGateway` portu üzerinden) | `PaymentCompleted`, `PaymentFailed`, `PaymentRefunded` | `OrderPlaced`, `OrderCancelled`, `StockReservationFailed` |
| **inventory** | `StockItem` | Stok, rezervasyon, rezervasyon iptali | `StockReserved`, `StockReservationFailed` | `OrderPlaced`, `PaymentCompleted`, `OrderCancelled`, `ShipmentDispatched` |
| **shipping** | `Shipment` | Gönderi oluşturma, kargoya verme, teslim | `ShipmentDispatched`, `ShipmentDelivered` | `OrderPlaced`, `StockReserved`, `OrderCancelled` |

`shared` paketi küçük bir shared kernel'dır: `Money`, `AggregateRoot`, `DomainEvent`, `DomainException`, `Assert` ve Kafka altyapısı (`KafkaEventSender`, `Topics`).

## Sipariş akışı

```
Order ──OrderPlaced──▶ Payment ──PaymentCompleted──▶ Inventory ──StockReserved──▶ Shipping
  ▲                       │                              │                           │
  │◀── PaymentFailed ─────┘                              │                           │
  │◀── PaymentRefunded ◀── (iade) ◀── StockReservationFailed                         │
  │◀──────────────── ShipmentDispatched / ShipmentDelivered ─────────────────────────┘
```

- **Mutlu yol:** `PLACED → PAID → SHIPPED → DELIVERED`
- **Ödeme reddi:** sipariş iptal edilir.
- **Stok yetersiz:** ödeme iade edilir, sipariş iptal edilir (telafi adımı).
- **Müşteri iptali:** ödeme iade edilir, stok serbest bırakılır, gönderi iptal edilir.

## Katmanlar

Her context aynı dört paketten oluşur:

```
<context>/
├── domain/          Aggregate, entity, value object, domain event, repository arayüzü. Saf Java, framework yok.
├── application/     *Service (inbound port) + *ApplicationService: yükle → domain metodunu çağır → kaydet → yayınla.
├── infrastructure/  In-memory repository, Kafka publisher/listener, *Messages / *InboundMessages (anti-corruption layer).
└── api/             REST controller ve istek DTO'ları.
```

Bağımlılık yönü dıştan içe doğrudur: `api` ve `infrastructure` → `application` → `domain`.

## Öne çıkan tasarım kararları

- **Context başına ayrı dil:** Order'da `ProductId` / `ShippingAddress`, Inventory'de `Sku`, Shipping'de `DeliveryAddress`. Hiçbir context başka bir context'in sınıfını import etmez.
- **Domain event ≠ integration event:** Aggregate'ler sealed `*Event` tipleri biriktirir; infrastructure bunları Kafka sözleşmesi olan `*Messages` record'larına çevirir.
- **Invariant'lar aggregate içinde:** setter yok; `markPaid()`, `cancel()`, `reserve()` gibi iş dilinde metodlar var.
- **Bir transaction = bir aggregate:** context'ler arası tutarlılık event'lerle, sonunda tutarlı (eventual consistency) sağlanır.
- **Sıra dışı gelen mesajlar:** henüz hazır olmayan veri için `RetryLaterException` fırlatılır, Kafka error handler mesajı kısa aralıklarla yeniden dener.

## Bilinçli basitleştirmeler

In-memory repository, transactional outbox yok (kaydet + yayınla dual-write), fiyat istemciden gelir, dead letter topic yok, eşzamanlılık / yarış durumları ele alınmadı.
Çalıştırma komutları, örnek istekler ve DDD kavram eşleştirme tablosu için [README](../README.md) dosyasına bakın.
