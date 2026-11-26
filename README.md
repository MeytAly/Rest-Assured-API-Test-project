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
  models/   İstek verileri için POJO
  tests/    API regresyon senaryoları
src/test/resources/  Test yapılandırması
presentation/        Ek sunum materyali
```

## Çalıştırma
Java 17 ve Maven yüklüyken proje kök dizininde şu komutu çalıştırın:

```shell
mvn clean test
```

Sunum: `Yapay_Zeka_Destekli_Yazilim_Test_Muhendisligi.pdf`