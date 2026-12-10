# Restaurant Order System

## Proje Bilgileri

- Öğrenci: Elif Naz Uçal
- Üniversite: İstanbul Arel Üniversitesi
- Bölüm: Bilgisayar Mühendisliği
- Ders: İleri Nesne Tabanlı Programlama
- Proje: Restaurant Order System

## Projenin Amacı

Nesne tabanlı programlama prensipleri, SOLID ilkeleri ve tasarım
kalıpları kullanılarak geliştirilen restoran sipariş yönetim sistemidir.

## Kullanılan Teknolojiler

- Java 17
- Maven
- JUnit 5
- Git ve GitHub
- PlantUML

## Sistem Özellikleri

- Menü ürünlerinin oluşturulması ve yönetilmesi
- Yiyecek, içecek ve tatlı kategorileri
- Müşteri yönetimi
- Sipariş oluşturma
- Siparişe ürün ekleme ve çıkarma
- Sipariş toplamının hesaplanması
- Nakit ve kredi kartı ile ödeme simülasyonu
- Sipariş iptal işlemleri
- Otomatik sipariş durum bildirimleri
- Muhasebe gelir hesaplaması
- Özel exception hiyerarşisi
- Başarılı ve başarısız senaryolar için birim testleri

## Design Patterns

### Strategy Pattern

PaymentStrategy interface'i üzerinden CashPayment ve
CreditCardPayment sınıfları farklı ödeme algoritmalarını uygular.

### Observer Pattern

Order sınıfındaki durum değişiklikleri kayıtlı KitchenObserver,
CustomerObserver ve AccountingObserver nesnelerine bildirilir.

### Simple Factory

MenuItemFactory sınıfı ürün kategorisine göre Food,
Drink ve Dessert nesnelerinin oluşturulmasını sağlar.

Simple Factory, GoF Factory Method kalıbından farklı bir
nesne oluşturma yaklaşımıdır.

## SOLID Prensipleri

- SRP: Sınıfların sorumlulukları birbirinden ayrılmıştır.
- OCP: Yeni ödeme stratejileri ve gözlemciler mevcut Order
  sınıfı değiştirilmeden eklenebilir.
- LSP: Alt sınıflar ortak üst türleri üzerinden kullanılabilir.
- ISP: PaymentStrategy ve OrderObserver küçük ve odaklı
  interface'lerdir.
- DIP: Order sınıfı somut ödeme ve bildirim sınıfları yerine
  soyutlamalara bağımlıdır.

## Proje Yapısı

    RestaurantOrderSystem/
    ├── src/
    │   ├── main/java/restaurant/
    │   │   ├── model/
    │   │   ├── enums/
    │   │   ├── exception/
    │   │   ├── factory/
    │   │   ├── observer/
    │   │   ├── payment/
    │   │   └── service/
    │   └── test/java/restaurant/
    ├── docs/
    │   ├── uml.puml
    │   ├── uml.png
    │   └── uml.svg
    ├── pom.xml
    └── README.md

## UML Sınıf Diyagramı

![UML Class Diagram](docs/uml.png)

## Projenin Çalıştırılması

Projeyi klonlamak için:

    git clone https://github.com/ElifUcal/RestaurantOrderSystem.git

    cd RestaurantOrderSystem

Bütün testleri çalıştırmak için:

    mvn clean test

Restoran senaryo testini çalıştırmak için:

    mvn -Dtest=RestaurantScenarioTest test

Observer testlerini çalıştırmak için:

    mvn -Dtest=OrderObserverTest test

Ödeme stratejisi testlerini çalıştırmak için:

    mvn -Dtest=CashPaymentTest,CreditCardPaymentTest test

## Exception Yönetimi

Bütün özel iş kuralı exception sınıfları RestaurantException
sınıfından türetilmiştir. RuntimeException tabanlı unchecked
exception yaklaşımı kullanılmıştır.

## Test Yaklaşımı

JUnit 5 ile başarılı işlemler, hatalı girdiler, sınır değerleri,
sipariş durumları, ödeme algoritmaları ve gözlemci bildirimleri
test edilmektedir.

Tarihe bağlı işlemlerde tarih bilgisi parametre olarak alınarak
testlerin sistem saatinden bağımsız çalışması sağlanmıştır.

## Proje Kapsamı

Proje akademik amaçlıdır. Gerçek banka entegrasyonu,
SMS, e-posta, veritabanı veya kullanıcı arayüzü içermez.

Sistem JUnit testleri üzerinden çalıştırılmaktadır.
