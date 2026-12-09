# Bankacılık Sistemi

İleri Nesne Tabanlı Programlama dersi için Java ile geliştirilmiş bir banka modeli. Vadesiz ve tasarruf hesapları açılabilir. Para yatırma, çekme, transfer, işlem geçmişi, aylık faiz ve hesap dondurma desteklenir.

## İş kuralları

- Vadesiz hesap çekim veya giden transfer sonrası 0 TL’ye kadar düşebilir. Tasarruf hesabında en az 100 TL kalır.
- Aylık faiz vadesiz hesapta %0,5, tasarruf hesabında %2’dir. Aynı ay için ikinci kez faiz uygulanamaz.
- Dondurulan hesapta parasal işlemler engellenir. Bakiye ve işlem geçmişi okunabilir.

## Ödev sürümünü test etme

JDK 17 veya üzeri ve Maven gerekir. Proje kökünde şu komutları çalıştır:

```powershell
git switch main
mvn clean test
```

`main` dalındaki bankacılık işlemleri JUnit testleriyle çalıştırılır. İş kuralları `banking.domain` paketinde yer alır. Hesap türleri, çekim sınırını ve faiz oranını Template Method ile özelleştirir.

## Swagger demosu

Spring Boot API ve Swagger UI, `feature/banking-api` dalında yer alır:

```powershell
git switch feature/banking-api
mvn spring-boot:run
```

[Swagger UI’ı aç](http://127.0.0.1:8081/swagger-ui/index.html). Önce `POST /api/accounts` ile bir hesap aç, ardından para yatırma ve diğer işlemleri dene. Hesaplar bellekte tutulur ve sunucu yeniden başladığında sıfırlanır.
