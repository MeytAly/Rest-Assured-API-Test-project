# REST Assured API Regresyon Testleri

Bu proje, REST API uç noktalarını otomatik olarak doğrulayan bir regresyon testi çalışmasıdır. `GET` ve `POST` istekleri; durum kodu, yanıt içeriği ve yanıt süresi açısından kontrol edilir.

## Kullanılan Teknolojiler
- Java 17
- Maven
- JUnit 5
- REST Assured

## Klasör Yapısı
```text
src/test/java/com/project/api/
  base/     Ortak test ve istek/yanıt yapılandırması
  config/   Test yapılandırma yönetimi (TestConfig.java)
  models/   İstek verileri için POJO
  tests/    API regresyon senaryoları
src/test/resources/  Test yapılandırması
```

## Çalıştırma
Java 17 ve Maven yüklüyken proje kök dizininde şu komutu çalıştırın:

```shell
mvn clean test
```

## Test Değerlerini Değiştirme

Öğretmenin değiştirmesi istenebilecek temel değerler `src/test/resources/test-config.properties` dosyasındadır:

- `api.baseUri`: test edilen API adresi
- `max.response.time.ms`: beklenen maksimum yanıt süresi
- `timeout.connection.ms`: bağlantı zaman aşımı
- `timeout.socket.ms`: soket zaman aşımı

Aynı değerler Maven komutunda Java sistem özellikleri olarak da geçersiz kılınabilir:

```shell
mvn clean test -Dmax.response.time.ms=3000 -Dapi.baseUri=https://jsonplaceholder.typicode.com
```

Sunum: `Yapay_Zeka_Destekli_Yazilim_Test_Muhendisligi_Sunumu.pdf`