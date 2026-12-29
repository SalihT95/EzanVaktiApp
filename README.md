<div align="center">

<img src="docs/images/hero_banner.jpg" alt="Ezan Vakti: Kur'an & Tefsir Banner" width="100%" />

<br />

<img src="composeApp/src/commonMain/composeResources/drawable/app_logo.png" alt="Ezan Vakti Logo" width="96" height="96" />

# Ezan Vakti: Kur'an & Tefsir

**Android ve iOS için %100 Çevrimdışı Öncelikli (Offline-First) Kotlin Multiplatform & Compose Multiplatform İslami Yaşam Asistanı**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.1.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.7.3-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/compose-multiplatform/)
[![Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![iOS](https://img.shields.io/badge/iOS-15.0%2B-000000?style=for-the-badge&logo=apple&logoColor=white)](https://developer.apple.com/ios/)
[![Offline-First](https://img.shields.io/badge/%C3%87evrimd%C4%B1%C5%9F%C4%B1-Room%20KMP%20%2B%20SQLite-0F4D3A?style=for-the-badge&logo=sqlite&logoColor=white)](#-mimari-ve-teknoloji-yığını)

[Özellikler](#-öne-çıkan-özellikler) •
[Ekran Görüntüleri](#-arayüz-önizlemeleri) •
[Widget & Bildirimler](#-widget-sistemi-ve-bildirimler) •
[Mimari](#-mimari-ve-teknoloji-yığını) •
[Kurulum](#-kurulum-ve-çalıştırma) •
[Kaynaklar](#-resmi-içerik-kaynakları-ve-atıflar)

</div>

---

## 📖 Proje Hakkında

**Ezan Vakti: Kur'an & Tefsir**, günlük namaz vakitlerini takip etmenin ötesinde, kullanıcıya her gün kısa ve düzenli bir **Kur'an, Tefsir ve Hadis** okuma alışkanlığı kazandırmayı hedefleyen modern bir **Kotlin Multiplatform (KMP)** uygulamasıdır.

Tüm temel içerikler (114 sure / 6.236 ayet Arapça + Türkçe meal + ayet bazlı el-Muhtasar tefsiri, 169 sahih hadis ve astronomik namaz vakti hesaplayıcısı) cihaz içi **Room KMP + Bundled SQLite** veritabanında saklanır. Bu sayede uygulama **internet bağlantısı olmadan da eksiksiz çalışır**.

---

## ✨ Öne Çıkan Özellikler

### 🕌 Namaz Vakitleri, Ek Vakitler ve Aylık İmsakiye
- **Kaydırmasız 6 Ana Vakit Görünümü:** İmsak, Güneş, Öğle, İkindi, Akşam ve Yatsı vakitleri ana ekranda tek bakışta 3×2 düzenli ızgara (grid) yapısında sunulur; canlı geri sayım sayacı anlık güncellenir.
- **Ek (Nafile & Kerahat) Vakitler:** Açılır/kapanır kartta **İşrak / Kuşluk (Duhâ)**, **İstivâ Kerahat**, **Evvâbîn**, **Gece Yarısı (Nısf-ı Leyl)** ve **Teheccüd (Seher)** vakitleri gösterilir.
- **Modern Aylık İmsakiye:** Sabit tablo başlıklı, açıldığında otomatik bugüne kayan, Cuma günlerini ve Hicrî takvimi vurgulayan, satır tıklandığında o günün ek vakitlerini gösteren tam ekran imsakiye.
- **Diyanet Uyumlu + Çevrimdışı Yedek:** Çevrimiçi iken Aladhan API (`method=13`, Diyanet) ile aylık senkronizasyon; internet yoksa dinamik saat dilimi (`TimeZone.offsetAt`) destekli yerel astronomik hesaplayıcı (`OfflinePrayerTimeCalculator`).

### 📍 Akıllı Konum Yönetimi (Android & iOS)
- **Otomatik GPS / Ağ Konumu:** Android'de `FUSED_PROVIDER` + paralel `GPS/NETWORK` yarışı ve API 33+ asenkron `Geocoder`; iOS'ta `CoreLocation` entegrasyonu ile il/ilçe hassasiyetinde konum tespiti.
- **81 İl + Uluslararası Katalog:** İlk açılışta veya Ayarlar'dan tek dokunuşla manuel şehir seçimi.

### 📖 Tam Çevrimdışı Kur'an-ı Kerim, Tefsir ve Hadis
- **114 Sure, 6.236 Ayet:** Arapça Osmânî hat metni, **Dr. Ali Özek ve diğerleri Türkçe Meali** ve her ayetin altında açılıp kapanabilen **el-Muhtasar Tefsiri**.
- **Tefsir Kütüphanesi (2 Sekmeli):** **40 kapsamlı konulu tefsir** (nüzul sebebi, öne çıkan dersler, favori ve arama) + **114 Surenin tamamı (6.236 ayet) el-Muhtasar Sure Tefsiri** okuyucusu.
- **Hadis-i Şerifler:** 25 tematik hadis + 144 resmi **HadeethEnc** açıklamalı Türkçe hadis; dinamik kategori filtreleme, sıhhat derecesi rozeti ve favoriler.
- **Günün Okuması (Alışkanlık Akışı):** 40 gün boyunca tekrar etmeyen günlük rastgele bir tefsir, o konuyla bağlamlı bir hadis ve ilgili Kur'an ayetlerinden oluşan 3 adımlı okuma ekranı. Alev ikonu yerine huzurlu **Haftalık 7 Halka İstikrar Takibi** ve 30 günlük okuma özeti.

### 🎨 4 Özel Tema ve Yüksek Performans
- **Tema Seçenekleri:** `Sistem`, `Açık` (Zümrüt `#0F4D3A` & Altın `#D4AF37`), `Göz Dostu Gri` ve `Antrasit Koyu` + okuma kâğıdı tonu (`#F9F7F2`).
- **Hızlı Açılış & Düşük I/O:** Room KMP `v4` (`WRITE_AHEAD_LOGGING` + `surahNumber` indeksi), iki aşamalı arka plan veri yükleme (`DatabaseSeeder`) ve anlık sure yükleme (`ensureSurahSeededOnDemand`).

---

## 📱 Arayüz Önizlemeleri

<table>
  <tr>
    <td align="center" width="25%">
      <img src="stitch_prayer_dashboard/prayer_dashboard_1/screen.png" alt="Ana Sayfa ve Namaz Vakitleri" width="210" /><br />
      <b>Ana Sayfa & Vakitler</b><br />
      <sub>Canlı geri sayım, vakitler ve günlük hedef</sub>
    </td>
    <td align="center" width="25%">
      <img src="stitch_prayer_dashboard/quran_reading_mode/screen.png" alt="Kur'an Okuma Modu" width="210" /><br />
      <b>Kur'an Okuma Modu</b><br />
      <sub>Arapça metin, Türkçe meal ve ayet tefsiri</sub>
    </td>
    <td align="center" width="25%">
      <img src="stitch_prayer_dashboard/prayer_dashboard_3/screen.png" alt="İbadet Takibi" width="210" /><br />
      <b>İbadet Takibi</b><br />
      <sub>Günlük 5 vakit namaz ve istikrar özeti</sub>
    </td>
    <td align="center" width="25%">
      <img src="stitch_prayer_dashboard/prayer_dashboard_4/screen.png" alt="Ayarlar ve Bildirimler" width="210" /><br />
      <b>Ayarlar & Tercihler</b><br />
      <sub>Tema, konum, bildirim ve widget yönetimi</sub>
    </td>
  </tr>
</table>

> *Not: Yukarıdaki ekranlar uygulamanın Zümrüt & Altın tasarım sistemine ait arayüz önizlemeleridir. Gerçek uygulama ayrıca tam ekran Aylık İmsakiye, Günün Okuması (3 adımlı Kur'an + Tefsir + Hadis), Tefsir Kütüphanesi, Hadis-i Şerifler, Göz Dostu Gri ve Antrasit Koyu temalarını da içerir.*

---

## 🧩 Widget Sistemi ve Bildirimler

Ortak KMP `WidgetSnapshot` ve `WidgetAndNotificationBridge` katmanı sayesinde hem Android hem iOS widget'ları **%100 çevrimdışı** ve minimum pil tüketimiyle çalışır:

| Platform | Bileşen | Açıklama |
| :--- | :--- | :--- |
| **Android** | `CompactPrayerWidgetProvider` (`2×2`) | Şehir, sıradaki vakit ve native `Chronometer` canlı geri sayımı |
| **Android** | `DailyPrayersWidgetProvider` (`4×1`) | Günlük 6 vaktin tamamı + dinamik aktif vakit vurgusu ve sayaç (`home_screen\|keyguard`) |
| **Android** | `DailyVerseWidgetProvider` (`4×2`) | Kilit/ana ekranında Günün Ayeti + sıradaki vakit |
| **Android** | **Sabit Bildirim & Kilit Ekranı Widget'ı** | Özel `RemoteViews` (`VISIBILITY_PUBLIC`), 6 vakit şeridi + isteğe bağlı Günün Ayeti |
| **Android** | **Vakit Alarmları** | `AlarmManager` + `PrayerAlarmReceiver` + `BootCompletedReceiver` (vakit & 15 dk öncesi) |
| **iOS** | **WidgetKit (`EzanVaktiWidgets.swift`)** | Kilit ekranı (`.accessoryRectangular`, `.accessoryCircular`, `.accessoryInline`) + Ana ekran (`systemSmall`, `systemMedium`) + `UNUserNotificationCenter` |

---

## 🏗 Mimari ve Teknoloji Yığını

Uygulama **Clean Architecture + MVVM** prensipleriyle, iş mantığı ve arayüzün tamamına yakını `commonMain` altında paylaşılacak şekilde tasarlanmıştır.

```mermaid
flowchart TD
    UI["Compose Multiplatform UI\n(Home • Günün Okuması • Kur'an • Tefsir • Hadis • İmsakiye • Ayarlar)"]
    VM["ViewModels & UseCases\n(StateFlow • GetNextPrayerTime • GetDailyTefsirAndHadith)"]
    REPO["Repositories (Offline-First)\n(Prayer • Quran • Tefsir • Hadith • DailyReading • Preferences)"]
    LOCAL["Room KMP v4 + Bundled SQLite (WAL)\n& Multiplatform Settings"]
    REMOTE["Ktor HTTP Client (HTTPS)\n(Aladhan Diyanet API • Fallback Quran API)"]
    PLATFORM["Platform Köprüleri (expect / actual)\nAndroid: Fused/GPS • AppWidgets • AlarmManager\niOS: CoreLocation • WidgetKit (App Group) • UNUserNotificationCenter"]

    UI --> VM
    VM --> REPO
    REPO --> LOCAL
    REPO --> REMOTE
    VM --> PLATFORM
```

### Kullanılan Teknolojiler

| Katman | Kütüphane / Araç | Sürüm |
| :--- | :--- | :--- |
| **Dil & Platform** | Kotlin Multiplatform (Android + iOS) | `2.1.0` |
| **Arayüz (UI)** | Compose Multiplatform + Material 3 | `1.7.3` |
| **Navigasyon** | JetBrains Navigation Compose (Type-Safe Routes) | `2.8.0-alpha10` |
| **Bağımlılık Enjeksiyonu** | Koin Multiplatform | `4.0.0` |
| **Yerel Veritabanı** | Room KMP + Bundled SQLite (`WAL` modu) + KSP | `2.7.0-alpha11` / `2.5.0-alpha11` |
| **Ağ İletişimi** | Ktor (`OkHttp` Android / `Darwin` iOS) | `3.0.3` |
| **Ayarlar & Tercihler** | Multiplatform Settings | `1.3.0` |
| **Tarih & Asenkron** | `kotlinx-datetime` & `kotlinx-coroutines` | `0.6.1` / `1.10.1` |
| **Build & Optimizasyon** | Gradle `8.14.3`, AGP `8.7.3`, R8 / ProGuard | `minSdk 24` / `targetSdk 35` / `iOS 15.0+` |

---

## 📂 Proje Yapısı

```text
EzanVaktiApp/
├── composeApp/
│   ├── schemas/                             # Room KMP dışa aktarılan veritabanı şemaları (v1–v4)
│   ├── proguard-rules.pro                   # Release R8/ProGuard kuralları
│   └── src/
│       ├── commonMain/
│       │   ├── composeResources/
│       │   │   ├── drawable/app_logo.png    # Uygulama logosu
│       │   │   └── files/                   # Çevrimdışı TSV veri setleri (6.236 ayet + 144 hadis)
│       │   └── kotlin/com/turkoglu/ezanvaktiapp/
│       │       ├── core/                    # Konum, Widget köprüsü, tema renkleri, Result
│       │       ├── data/                    # Room DAO/Entity, DatabaseSeeder, Ktor, Repository
│       │       ├── domain/                  # Modeller, Repository arayüzleri, UseCase'ler
│       │       ├── di/                      # Koin modülleri
│       │       └── ui/                      # Compose ekranları, ViewModel'ler, Tema, Navigasyon
│       ├── androidMain/                     # MainActivity, AppWidgets, Bildirimler, GPS, Adaptive Icon
│       ├── iosMain/                         # MainViewController, CoreLocation, WidgetKit köprüsü
│       └── commonTest/                      # Birim testleri (vakit, konum, günlük eşleşme, TSV parser)
├── iosApp/
│   ├── iosApp/                              # Xcode projesi, Info.plist, AppIcon, LaunchBackground
│   └── PrayerWidgets/EzanVaktiWidgets.swift # iOS WidgetKit (Kilit & Ana Ekran widget'ları)
├── scripts/
│   └── update_islamic_content.ps1           # Resmi QuranEnc & HadeethEnc veri güncelleme betiği
├── docs/images/                             # README görselleri
└── PLAN_VE_YAPILACAKLAR.md                  # Geliştirme yol haritası ve teknik kararlar
```

---

## 🚀 Kurulum ve Çalıştırma

### Gereksinimler
- **JDK 17** veya **JDK 21** *(Gradle `8.14.3` ile tam uyumludur; JDK 25 desteklenmez)*
- **Android Studio** (Ladybug veya üzeri)
- **macOS & Xcode 15+** *(yalnızca iOS derlemesi ve WidgetKit hedefi için)*

### 1. Repoyu Klonlayın
```bash
git clone https://github.com/SalihT95/EzanVaktiApp.git
cd EzanVaktiApp
```

### 2. Android Derleme ve Testler
**Windows (PowerShell):**
```powershell
.\gradlew.bat :composeApp:compileCommonMainKotlinMetadata :composeApp:assembleDebug :composeApp:testDebugUnitTest --no-daemon
```

**Release (R8/Minify açık) APK Derleme:**
```powershell
.\gradlew.bat :composeApp:assembleRelease --no-daemon
```

**macOS / Linux:**
```bash
./gradlew :composeApp:assembleDebug :composeApp:testDebugUnitTest --no-daemon
```

### 3. iOS Çalıştırma (macOS)
1. `iosApp/iosApp.xcodeproj` projesini Xcode ile açın.
2. `iosApp/Configuration/Config.xcconfig` içinde geliştirici `TEAM_ID` değerinizi tanımlayın.
3. Kilit/Ana ekran widget'ları için `iosApp/PrayerWidgets/EzanVaktiWidgets.swift` dosyasını bir **Widget Extension** hedefi olarak ekleyin ve App Group olarak `group.com.turkoglu.ezanvaktikuran` tanımlayın.

### 4. Çevrimdışı Kur'an & Hadis Veri Setini Güncelleme
Yeni bir mağaza sürümü öncesinde resmi kaynaklardan en güncel verileri tek komutla çekmek için:
```powershell
.\scripts\update_islamic_content.ps1
```

---

## 📚 Resmi İçerik Kaynakları ve Atıflar

Uygulamadaki Kur'an meali, tefsir ve hadis içerikleri **IslamHouse.com / QuranEnc.com / HadeethEnc.com** ekibinin yazılı izniyle, metinlerde hiçbir değişiklik yapılmadan ve kullanıcıya tamamen ücretsiz olarak sunulmaktadır:

- **Türkçe Kur'an Meali:** *Dr. Ali Özek ve diğerleri, sürüm 1.0.1.* Metin [QuranEnc.com](https://quranenc.com/en/browse/turkish_shahin) sitesinden alınmıştır.
- **Türkçe Ayet Tefsiri:** *el-Muhtasar Tefsiri (Tefsir Kur'an Araştırmaları Merkezi — Tafsir Center for Quranic Studies), sürüm 1.1.0.* Kaynak: [QuranEnc.com](https://quranenc.com/en/browse/turkish_mokhtasar).
- **Hadis-i Şerifler:** Kaynak: [HadeethEnc.com](https://hadeethenc.com/) ([IslamicContent.org](https://islamiccontent.org/)).
- **Namaz Vakitleri:** [Aladhan API](https://aladhan.com/prayer-times-api) (Diyanet İşleri Başkanlığı hesaplama metodu, `method=13`) ve çevrimdışı astronomik hesaplama motoru.

---

## 👨‍💻 Geliştirici

**Salih Türkoğlu**  
GitHub: [@SalihT95](https://github.com/SalihT95)
