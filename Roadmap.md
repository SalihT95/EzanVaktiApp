# 🕌 Ezan Vakti & Dini Asistan (KMP)

**EzanVaktiApp**, Kotlin Multiplatform (KMP) ve Compose Multiplatform kullanılarak geliştirilen, Android ve iOS platformlarında çalışan, **Offline-First (Çevrimdışı Öncelikli)** mimariye sahip modern bir dini asistan uygulamasıdır.

Bu proje, **Clean Architecture**, **MVI/MVVM** desenleri ve güncel **Jetpack** kütüphaneleri kullanılarak, endüstri standartlarında ölçeklenebilir bir yapıda tasarlanmıştır.

## 🛠 Teknoloji Yığını (Tech Stack)

* **Dil:** Kotlin (%100)
* **Platform:** Kotlin Multiplatform (Android & iOS)
* **UI Framework:** Jetpack Compose Multiplatform
* **Architecture:** Clean Architecture + MVVM
* **Network:** Ktor Client (Content Negotiation, Serialization)
* **Serialization:** Kotlinx Serialization
* **Database:** Room Database (KMP - SQLite)
* **DI (Dependency Injection):** Koin
* **Async:** Coroutines & Flow
* **Date/Time:** Kotlinx Datetime
* **Navigation:** Navigation Compose
* **APIs:** Aladhan (Prayer Times), AlQuran Cloud (Quran)

---

## 🗺️ Proje Yol Haritası ve İlerleme Durumu

Proje toplam **6 Faz** olarak planlanmıştır. Şu an **Faz 1 tamamlanmış** ve **Faz 2 sürecine girilmiştir.**

### ✅ Faz 1: Proje Kurulumu ve Çekirdek Yapı (Foundation)
*Projenin iskeletinin oluşturulması ve temel mimari kararların uygulanması.*
- [x] **Proje Başlangıcı:** KMP Wizard ile Android ve iOS modüllerinin (Shared UI) oluşturulması.
- [x] **Bağımlılık Yönetimi:** `libs.versions.toml` (Version Catalog) ile tüm kütüphanelerin konfigürasyonu.
- [x] **Mimari Katmanlar:** `data`, `domain`, `ui` ve `core` paket yapısının Clean Architecture'a uygun kurulması.
- [x] **Core Modülü:**
    - [x] `Result` (Railway Oriented Programming) yapısının kurulması.
    - [x] `Error` interface ve `DataError` enum sınıflarının tanımlanması.
- [x] **Domain Temelleri:**
    - [x] `PrayerTimes` (Entity) modelinin oluşturulması.
    - [x] `PrayerRepository` interface (Sözleşme) tanımlanması.
- [x] **API Analizi:** Postman koleksiyonunun hazırlanması ve "Offline-First" stratejisinin belirlenmesi.

### 🔄 Faz 2: Veri Katmanı ve İş Mantığı (Data & Business Logic)
*Verinin API'den çekilmesi, yerel veritabanına kaydedilmesi ve yönetilmesi.*
- [ ] **DTO (Data Transfer Objects):**
    - [ ] `PrayerResponseDto` (Aladhan API yanıt modeli).
    - [ ] `QuranResponseDto` (AlQuran API yanıt modeli).
- [ ] **Networking (Ktor):**
    - [ ] `KtorClient` konfigürasyonu (Timeout, Logger, Serializer).
    - [ ] `PrayerService` (API isteklerini atan sınıf).
- [ ] **Local Database (Room):**
    - [ ] `PrayerEntity` ve `QuranEntity` tablolarının tasarımı.
    - [ ] `PrayerDao` ve `QuranDao` (SQL sorguları).
    - [ ] `AppDatabase` kurulumu.
- [ ] **Repository Implementation:**
    - [ ] `PrayerRepositoryImpl` (Caching Strategy: Önce DB -> Yoksa API -> DB'ye Yaz).
- [ ] **Dependency Injection (Koin):**
    - [ ] `appModule`, `networkModule`, `databaseModule` tanımları.

### ⏳ Faz 3: Domain UseCase'ler
*Uygulamanın iş kurallarının (Business Rules) yazılması.*
- [ ] `GetMonthlyPrayerTimesUseCase` (Tüm ayın verisini yönetir).
- [ ] `GetNextPrayerTimeUseCase` (Geri sayım sayacı için hesaplama).
- [ ] `GetDailyVerseUseCase` (Günün ayetini getirme).
- [ ] `GetSurahListUseCase` (Kuran surelerini listeleme).

### ⏳ Faz 4: Kullanıcı Arayüzü (UI - Compose)
*Ekranların ve kullanıcı etkileşimlerinin tasarlanması.*
- [ ] **Theme & Design System:** Renk paleti, tipografi ve ortak bileşenler (Cards, Buttons).
- [ ] **Navigation:** `NavHost` kurulumu ve rota (Route) tanımları.
- [ ] **Ana Ekran (Home):**
    - [ ] Vakit kartları ve geri sayım sayacı.
    - [ ] Günün ayeti kartı.
- [ ] **Kuran Ekranı:**
    - [ ] Sure listesi ve detay okuma sayfası.
- [ ] **Ayarlar Ekranı:** Şehir seçimi ve tema ayarları.

### ⏳ Faz 5: Platform Spesifik Özellikler (Expect/Actual)
*Android ve iOS'in kendine has özelliklerinin entegrasyonu.*
- [ ] **Konum Servisi (Location):**
    - [ ] Android: FusedLocationProvider.
    - [ ] iOS: CoreLocation.
- [ ] **Bildirimler (Notifications):**
    - [ ] Ezan vaktinde bildirim gönderme mekanizması.
- [ ] **İzin Yönetimi:** Konum ve bildirim izinlerinin istenmesi.

### ⏳ Faz 6: Test ve Optimizasyon
- [ ] **Unit Tests:** UseCase ve Repository testleri.
- [ ] **UI Tests:** Compose önizlemeleri ve testleri.
- [ ] **Release:** Proguard kuralları ve App Store/Play Store hazırlığı.

---

## 📂 Klasör Yapısı (Clean Architecture)

```text
commonMain/kotlin/com/turkoglu/ezanvaktiapp
├── core/                # Ortak yardımcı sınıflar (Result, Error)
├── data/
│   ├── remote/          # API İstekleri (Ktor, DTOs)
│   ├── local/           # Veritabanı (Room Entities, DAOs)
│   └── repository/      # Repository Implementasyonları
├── domain/
│   ├── model/           # Saf veri modelleri
│   ├── repository/      # Interface tanımları
│   └── usecase/         # İş mantığı
├── ui/
│   ├── components/      # Ortak UI bileşenleri
│   ├── screens/         # Sayfalar (Home, Quran, Settings)
│   ├── theme/           # Tasarım sistemi
│   └── viewmodel/       # Ekran mantığı (State management)
└── di/                  # Koin Modülleri