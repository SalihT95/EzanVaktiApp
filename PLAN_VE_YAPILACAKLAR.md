# Ezan Vakti — Proje Bağlamı, Fikirler ve Yapılacaklar Listesi

> **Bu dosyanın amacı:** Yeni bir sohbet açıldığında tüm proje bağlamını, mevcut mimariyi, alınan kararları ve sıradaki yapılacakları sıfır bağlam kaybıyla korumak. Yeni sohbette *"PLAN_VE_YAPILACAKLAR.md dosyasını oku ve sıradaki maddeden devam et"* demeniz yeterlidir.

---

## 1. Mevcut Proje Özeti (Tamamlananlar)

- **Teknoloji:** Kotlin Multiplatform (Android + iOS) + Compose Multiplatform `1.7.3` + Kotlin `2.1.0` + Gradle `8.14.3` (JDK 21/17 ile uyumlu) + AGP `8.7.3`.
- **Mimari:** Clean Architecture + MVVM + Koin DI (`4.0.0`) + Ktor (`3.0.3`, HTTPS + Timeout) + Room KMP (`2.7.0-alpha11`, `BundledSQLiteDriver`) + Multiplatform Settings (`1.3.0`) + Navigation Compose (`2.8.0-alpha10`).
- **Tasarım Dili:** Zümrüt Yeşili (`#0F4D3A`), Altın Vurgu (`#D4AF37`), Açık Arka Plan (`#F6F8F7`), Okuma Kâğıdı (`#F9F7F2`), Koyu Mod (`#12201C` / `#1A2C26`).
- **Mevcut Çalışan Özellikler (%100 Çevrimdışı Öncelikli):**
  - Ana Sayfa (canlı geri sayım, vakitler, hızlı erişim kartları, günlük Kur'an hedefi, günlük rastgele tefsir + bağlamlı hadis kartı)
  - Kur'an-ı Kerim (114 sure listesi, 17 temel sure internetsiz hazır, diğerleri ilk açılışta Room'a önbelleklenir)
  - Tefsir Kütüphanesi (20 kapsamlı sure/ayet tefsiri — internetsiz, favori, arama, yazı boyutu)
  - Hadis-i Şerifler (8 kategoride 25 sahih hadis — internetsiz, favori, arama, açıklama)
  - Günün Okuması (3 adımlı Kur'an Ayetleri + Tefsir + Bağlamlı Hadis alışkanlık sayfası; alevsiz Haftalık 7 Halka istikrar takibi)
  - Aylık İmsakiye (tam ekran, sabit başlıklı, bugüne otomatik kayan, Cuma vurgulu, satır içi İşrak/Kerahat/Evvâbîn/Teheccüd detayı)
  - İbadet Takibi (günlük 5 vakit namaz takibi ve 30 günlük özet)
  - Ayarlar (konum, 4 tema: Sistem / Açık / Göz Dostu Gri / Antrasit Koyu, bildirim tercihleri, çevrimdışı aylık vakit indirme)
  - Release hazır ProGuard/R8 kuralları (`composeApp/proguard-rules.pro`) ve geçen birim testler (`ComposeAppCommonTest.kt`).

---

## 2. 6 Madde Hakkında Fikirler, Teknik Bulgular ve Tasarım Önerileri

### Madde 1 — Logo ve Mağaza Görselleri
- **Zamanlama Fikri:** Kesinlikle doğru strateji — mağaza ekran görüntülerini (Play Store & App Store) tüm ekranlar oturduktan sonra almak en doğrusu. Ancak **uygulama adı netleşir netleşmez logoyu şimdiden tasarlayıp** Android (Adaptive Icon) ve iOS (`AppIcon.appiconset` 1024×1024) ikonlarını eklemek uygulamaya hemen gerçek bir ürün kimliği kazandırır.
- **Logo Konsept Önerileri (Zümrüt `#0F4D3A` + Altın `#D4AF37`):**
  1. **Mihrap & Hilal (Minimal Modern):** Zümrüt yeşili zemin üzerinde ince altın çizgili bir mihrap kemeri ve içinde zarif hilal/yıldız.
  2. **Açık Kur'an & Kubbe (İlim + Vakit):** Alt kısımda açık kitap sayfaları, üstte ince kubbe veya hilal silüeti — hem ezan vakti hem Kur'an/tefsir vurgusu verir.
  3. **Geometrik Selçuklu Yıldızı & Hilal:** 8 köşeli İslami geometrik çerçeve içinde altın hilal — küçük boyutta (ikon ve kilit ekranında) çok net okunur.
- **Mağaza Paketi (En Son Aşamada):**
  - 1024×1024 App Icon, 1024×500 Play Store Feature Graphic.
  - 6–8 adet telefon ekran görüntüsü (Ana Sayfa + Canlı Sayaç, Günün Okuması, Tefsir, Hadis, Kur'an Okuma Modu, Aylık İmsakiye, Koyu Mod).

---

### Madde 2 — Konum Fonksiyonu Teknik İncelemesi (Bulunan Gerçek Sorunlar)
`LocationService.android.kt`, `LocationService.ios.kt`, `OfflinePrayerTimeCalculator.kt` ve `PrayerRepositoryImpl.kt` dosyaları tek tek incelendi. **6 önemli teknik eksik/hata tespit edildi:**

1. **Android `NETWORK_PROVIDER` Önceliği ve Emülatör/GPS Hatası (YÜKSEK):**
   - `LocationService.android.kt` içinde `networkEnabled` varsa yalnızca `NETWORK_PROVIDER` isteniyor, `GPS_PROVIDER` hiç denenmiyor. Emülatörlerde ve bazı gerçek cihazlarda `NETWORK_PROVIDER` açık görünse de 8 saniye boyunca yanıt vermeyip timeout'a düşüyor.
   - **Çözüm:** Android 12+ (API 31+) cihazlarda `LocationManager.FUSED_PROVIDER` kullanmak; yoksa `GPS_PROVIDER` ve `NETWORK_PROVIDER`'ı **paralel** dinleyip ilk gelen geçerli konumu almak.
2. **Android `getLastKnownLocation` Eski Konum (Stale) Hatası (ORTA):**
   - `getBestLastKnownLocation` sadece `accuracy` değerine bakıyor, zaman damgasını (`loc.time`) kontrol etmiyor. Günler önce başka şehirde alınmış eski bir GPS kaydı güncel konumun önüne geçebilir.
   - **Çözüm:** Konum yaşı kontrolü eklemek (ör. son 30 dakikadan yeni konumları önceliklendirmek).
3. **Android 13+ (API 33+) `Geocoder` ve Türkiye İl/İlçe Çözümleme (ORTA):**
   - `Geocoder.getFromLocation(...)` API 33+'ta deprecated; yeni `GeocodeListener` async API'si kullanılmalı ve `Geocoder.isPresent()` kontrol edilmeli.
   - Türkiye'de büyükşehirlerde il/ilçe alanları (`adminArea`, `subAdminArea`, `locality`) cihaz üreticisine göre değişebildiği için daha akıllı normalize kuralları eklenmeli (ör. `"İstanbul Province"` → `"İstanbul"`).
4. **iOS `CLLocationManager.delegate` Weak Reference Bug'ı (KRİTİK — iOS'ta Konum Alınamaz!):**
   - `LocationService.ios.kt` içinde `delegate` yerel değişken olarak oluşturulup `manager.delegate` (Objective-C'de `weak`) alanına atanıyor; strong referans tutulmadığı için GC çalıştığında delegate kaybolur ve iOS'ta konum callback'i asla dönmez.
   - Ayrıca `rememberLocationPermissionRequester` içinde ayrı bir `CLLocationManager` oluşturulup izin sonucu beklenmeden `onPermissionResult(true)` çağrılıyor.
   - **Çözüm:** `IosLocationProvider` içinde `activeManager` ve `activeDelegate` strong referansla tutulmalı; izin isteme ve konum alma tek bir `CLLocationManager` akışında birleştirilmeli.
5. **Çevrimdışı Hesaplamada Sabit Saat Dilimi / Yaz Saati (DST) Hatası (ORTA):**
   - `OfflinePrayerTimeCalculator.kt` içinde `defaultTimezoneOffset` sabit tablo (`Germany -> 1.0`, `UK -> 0.0`). Yaz saatinde (DST) veya listede olmayan ülkelerde 1 saat sapma olur.
   - **Çözüm:** `TimeZone.currentSystemDefault().offsetAt(...)` ile cihazın gerçek saat dilimi ofsetini dinamik hesaplamak.
6. **Diyanet İmsak / Fajr Kontrolü ve Kullanıcıya Konum Geri Bildirimi (DÜŞÜK-ORTA):**
   - Konum alındığında (GPS aktifken) koordinatların başarıyla güncellendiğini gösteren net bir geri bildirim + izin kalıcı reddedildiyse "Uygulama Ayarlarını Aç" yönlendirmesi eklenmeli.

---

### Madde 3 — Uygulama İsmi ve Paket Yapısı
> **Önemli:** Play Store ve App Store'da `applicationId` / `BUNDLE_IDENTIFIER` **ilk yayından sonra değiştirilemez**. Bu yüzden isim ve paket yapısını özelliklere devam etmeden **en başta** netleştirmek en sağlıklı yoldur.

- **İsim Önerileri:**
  - *Sade, Modern & Akılda Kalıcı:*
    - **Vakit & Nûr** (veya **Vakıtnur**)
    - **Mihrap** (veya **Mihrap: Ezan, Kur'an, Tefsir**)
    - **Sükûn** (veya **Sükûn Vakti**)
    - **Huzur Vakti**
    - **Nûr Vakti**
  - *Vakit + İlim / Alışkanlık Odaklı:*
    - **Vakit Yolu**
    - **Tefekkür Vakti**
    - **Kur'an & Vakit**
    - **Ezan & İlim**
    - **Vakit Rehberi**
- **Paket Yapısı Önerisi (İsim seçilince uygulanacak):**
  - Örnek (`mihrap` veya `huzurvakti` seçilirse):
    - Android `namespace` & `applicationId`: `com.turkoglu.<secilenad>` (örn. `com.turkoglu.mihrap`)
    - iOS `PRODUCT_BUNDLE_IDENTIFIER`: `com.turkoglu.<secilenad>`
    - Klasör ve Kotlin paketleri tek seferde temizlenerek tek tip hale getirilir.

---

### Madde 4 — Tüm Namaz Vakitlerinin Kaydırmasız Görünümü + Ek Vakitler (Evvâbîn, İşrak, Duhâ, Kerahat, Teheccüd)
- **Mevcut Sorun:** 6 vakit yatay kaydırmalı (`horizontalScroll`) şeritte durduğu için hepsi aynı anda görünmüyor; ayrıca API'den gelen ek bilgiler (`Imsak`, `Sunset`, `Midnight`, `Firstthird`, `Lastthird`) ve fıkhî ek vakitler gösterilmiyor.
- **Tasarım Önerisi:**
  1. **Kaydırmasız Tam Görünüm (6 Ana Vakit):**
     - Yatay kaydırma tamamen kaldırılır.
     - Tüm ekran boyutlarında kaydırmasız sığan **3×2 (2 satır, 3 sütun) zarif grid** (veya 6 eşit sütunlu kompakt şerit) ile **İmsak, Güneş, Öğle, İkindi, Akşam, Yatsı** tek bakışta görünür. Aktif/sıradaki vakit zümrüt + altın çerçeveyle vurgulanır.
  2. **Diğer Vakitler (Nafile & Kerahat & API Verileri):**
     - `PrayerResponseDto` ve `PrayerTimeEntity` içine Aladhan API'nin zaten gönderdiği `midnight`, `firstThird`, `lastThird` alanları eklenir (çevrimdışı hesaplayıcıda da gece uzunluğu `Akşam → İmsak` üzerinden birebir hesaplanır!).
     - Gösterilecek Ek Vakitler:
       - **İşrak / Kuşluk (Duhâ):** `Güneş + 45 dk` → `Öğle - 45 dk`
       - **Kerahat Vakti (İstivâ):** `Öğle - 45 dk` → `Öğle`
       - **Evvâbîn Vakti:** `Akşam` → `Yatsı` arası
       - **Gece Yarısı (Nısf-ı Leyl):** API `Midnight`
       - **Teheccüd (Seher) Vakti:** API `Lastthird` (Gecenin son üçte biri) → `İmsak`
     - **Sunum:** Ana vakit grid'inin hemen altında temiz bir **"Diğer Vakitler (İşrak • Kerahat • Evvâbîn • Teheccüd)"** açılır/kapanır veya kompakt bilgi şeridi (yanında kısaca vakit açıklaması için bilgi ikonu) yer alır; ana ekranı boğmadan tüm zengin bilgiyi sunar.

---

### Madde 5 — Günlük Okuma Alışkanlığı: "Günün Kur'an'ı / Günün Okuması" (Kur'an + Tefsir + Bağlamlı Hadis Bütünlüğü)
- **Harika Ürün Fikri:** Kullanıcıyı her gün 2–3 dakikalık anlamlı bir ibadet ve ilim rutinine alıştırır.
- **Sayfa İsmi Önerileri:**
  - **Günün Okuması** *(en sade ve kapsayıcı)*
  - **Günün Kur'an'ı**
  - **Günün Tefekkürü**
  - **Günlük İlim Yolculuğu**
- **Nasıl Çalışacak? (3'lü Bütünleşik Akış — %100 İnternetsiz):**
  1. **Ana Sayfa Kartı:**
     - Günün konusunu (`Konu: Zikir ve Kalp Huzuru`), bugünkü hedefi (`1 Sayfa/Bölüm Kur'an • 1 Tefsir • 1 Hadis`) ve kullanıcının **devamlılık göstergesini** gösterir.
     - **Tasarım Kararı (Önemli):** Alışkanlık/seri göstergesinde **kesinlikle alev/ateş ikonu kullanılmayacak.** Bunun yerine İslami estetiğe uygun huzurlu alternatiflerden biri kullanılacak:
       - *Seçenek A:* **Haftalık 7 Halka / Tesbih Noktaları** (`● ● ● ● ○ ○ ○` + *"5 Günlük İstikrar"*)
       - *Seçenek B:* **Altın Hilal / Yıldız Rozeti** (*"7 Gün Devamlılık"*)
       - *Seçenek C:* **Zeytin Dalı / Yeşeren Yaprak** (her okuma gününde canlanan minimal ikon)
     - Karta dokununca özel **"Günün Okuması"** sayfasına geçer.
  2. **"Günün Okuması" Sayfası (3 Sekmeli veya Adımlı Tek Sayfa):**
     - **Bölüm 1 — Günün Kur'an Sayfası / Ayetleri:** O günkü tefsirin ilgili ayet grubu/sayfası **Arapça + Diyanet Türkçe meali** ile doğrudan bu sayfada okunabilir (yazı boyutu ayarlı). Altında **"Bu Surenin Tamamını Kur'an'da Oku →"** butonu ile doğrudan `QuranReaderScreen`'e geçiş!
     - **Bölüm 2 — Günün Tefsiri:** Aynı ayetlerin detaylı açıklaması, nüzul sebebi ve öne çıkan dersler.
     - **Bölüm 3 — Bağlamlı Hadis-i Şerif:** Aynı konuyu destekleyen sahih hadis, Arapça metni, ravisi, kaynağı ve kısa hikmeti.
     - **Tamamlama Butonu:** En altta **"Bugünün Okumasını Tamamladım ✓"** butonu → bugünü Room DB'de tamamlandı olarak işaretler, seriyi (streak) artırır ve Ana Sayfadaki kartta `"Bugünkü okuma tamamlandı ✓"` rozetini gösterir.
  3. **Çevrimdışı Veri Bütünlüğü:**
     - 20 tefsirin tamamına ait ilgili Kur'an ayetleri (Arapça + Diyanet Türkçe meal) cihaz veritabanına gömülecek; böylece hangi gün gelirse gelsin **internetsiz ortamda dahi** Kur'an ayetleri + Tefsir + Hadis eksiksiz açılacak.

---

### Madde 6 — Aylık Görünümün Modern "İmsakiye" Tasarımına Dönüştürülmesi
- **Mevcut Sorun:** `AlertDialog` içinde dar alanda düz metin (`İms 05:42 • Gün 07:10 • ...`) okunması zor ve kullanıcı dostu değil.
- **Yeni Tasarım Planı:**
  - `AlertDialog` kaldırılıp tam ekran **`MonthlyPrayerTimesScreen` (Aylık İmsakiye)** sayfasına dönüştürülecek.
  - **Üst Başlık:** Seçili konum (`Kadıköy, İstanbul`), Miladi Ay & Yıl (`Aralık 2026`), Hicrî ay aralığı (`Cemâziyelâhir - Receb 1448`).
  - **Sabit (Sticky) Tablo Başlığı:** `Gün | İms | Gün | Öğl | İkn | Akş | Yat` (hizalı, monospace saat fontuyla kolay tarama).
  - **Görsel İyileştirmeler:**
    - **Bugünün satırı** zümrüt yeşili/altın çerçeveyle vurgulanır ve ekran açıldığında liste **otomatik bugünün satırına kayar**.
    - **Cuma günleri** ince altın rozetle belirtilir.
    - Geçmiş günler hafif soluk tonda görünür, gelecek günler net kontrastlıdır.
    - Her satırda kısa tarih + gün adı + Hicrî gün (`18 Cum • 28 C.Âhir`) yer alır.
    - Herhangi bir güne dokununca o günün **İşrak, Kerahat, Evvâbîn, Gece Yarısı ve Teheccüd** vakitlerini gösteren şık bir alt detay kartı açılır.

---

### Madde 8 — Widget Sistemi Tasarımı (Kilit Ekranı Ayet + Ana Ekran + Bildirim Widget'ı)

Tüm widget'lar ortak bir **KMP `WidgetSnapshot` (JSON / SharedPreferences / App Group)** katmanından beslenir; böylece hem **%100 internetsiz** çalışır hem de düşük bellek/pil tüketir (Android'de `Chronometer`, iOS'ta SwiftUI `Text(..., style: .timer)` ile sıfır pil tüketimli canlı geri sayım).

#### 1. Kilit Ekranı Widget'ları (Günün Ayeti & Vakit)
- **Kilit Ekranında Günün Ayeti:**
  - **iOS (iOS 16+ WidgetKit `.accessoryRectangular`):** Kilit ekranında saatin hemen altında zarif, okunaklı tek kart:
    - Üst satır: `GÜNÜN AYETİ • Ra'd 13:28`
    - Alt 2 satır: *"Bilesiniz ki kalpler ancak Allah'ı anmakla huzur bulur."*
    - Tıklayınca doğrudan **Günün Okuması** ekranına açılır.
  - **iOS Vakit Aksesuarları:**
    - `.accessoryCircular`: Dairesel ilerleme halkası + kalan dakika (`42dk`).
    - `.accessoryInline`: Tarih satırında tek satır (`İkindi 15:40 • 1s 12dk`).
    - **Live Activities & Dynamic Island (iOS 16.2+):** Sıradaki vakte (veya Ramazan'da iftar/sahura) canlı geri sayım.
  - **Android Kilit Ekranı:**
    - Destekleyen cihazlar (Android 15+ tabletler, Samsung LockStar vb.) için `appwidget-provider` üzerinde `android:widgetCategory="home_screen|keyguard"` etkinleştirilir.
    - **Tüm Android telefonlarda %100 çalışan kilit ekranı çözümü:** Aşağıdaki **Sabit Bildirim Çubuğu & Kilit Ekranı Widget Bildirimi** (kilit ekranında tam görünürlük `VISIBILITY_PUBLIC` ile her Android telefonda doğrudan kilit ekranında Ayet + Canlı Geri Sayım gösterir!).

#### 2. Ana Ekran (Home Screen) Widget'ları — 3 Ayrı Boyut
1. **Kompakt Vakit Widget'ı (`2×2` / iOS `systemSmall`):**
   - Şehir adı, sıradaki vakit (`İkindi • 15:40`), canlı geri sayım (`01:12:45`), Zümrüt/Antrasit/Göz Dostu Gri tema uyumu.
2. **Günlük 6 Vakit Şeridi (`4×1` veya `4×2` / iOS `systemMedium`):**
   - Üst satırda şehir + sıradaki vakit + kalan süre; alt satırda **İmsak, Güneş, Öğle, İkindi, Akşam, Yatsı** yan yana (aktif vakit altın çerçeveli).
3. **Günün Ayeti & Vakit Kartı (`4×2` / `4×3` / iOS `systemMedium`–`systemLarge`):**
   - Üstte ince şeritte sıradaki vakit & kalan süre; gövdede altın tırnak/çerçeve içinde **Günün Ayeti (Türkçe meal + sure/ayet + kaynak)**; altta *"Tefsirini Oku →"* (tıklayınca **Günün Okuması** açılır).

#### 3. Bildirim Çubuğu Canlı Widget'ı & Vakit Bildirimleri (Android + iOS)
- **Android Sabit (Ongoing) Bildirim Widget'ı (`NotificationCompat` + Özel `RemoteViews`):**
  - **Daraltılmış (Collapsed) Görünüm:** `İkindi • 15:40` | `Kalan 01:12:45` (native `Chronometer` sayacı — pil harcamaz!) + `Kadıköy, İstanbul`.
  - **Genişletilmiş (Expanded) & Kilit Ekranı Görünümü:** 6 vaktin tamamı yan yana + hemen altında **Günün Ayeti** (kısa Türkçe meal + sure adı).
  - **Ayarlar Kontrolü:** Kullanıcı Ayarlar'dan *"Bildirim Çubuğu Vakit Widget'ı"* ve *"Kilit Ekranında Günün Ayetini Göster"* seçeneklerini ayrı ayrı açıp kapatabilir.
- **Vakit Girişi ve Öncesi Hatırlatma Bildirimleri:**
  - Android: `AlarmManager` (exact/inexact alarm) + `BootCompletedReceiver` (telefon yeniden açılınca vakit alarmlarını otomatik yeniden kurar).
  - iOS: `UNUserNotificationCenter` ile önümüzdeki günlerin vakit bildirimlerini yerel olarak zamanlar (internetsiz çalışır).

---

## 3. Öncelikli Yapılacaklar Listesi (Uygulama Sırası)

- [x] **Adım 1 — İsim Seçimi ve Paket/ApplicationId Yeniden Yapılandırması (Madde 3)**
  - **Mağaza Adı:** `Ezan Vakti: Kur'an & Tefsir` (27 karakter — Play Store & App Store 30 karakter sınırına tam uyumlu)
  - **İkon Altı Kısa Ad:** `Ezan Vakti` (`strings.xml` + `Info.plist`)
  - **Yayın Paket Kimliği:** Android `applicationId = com.turkoglu.ezanvaktikuran`, iOS `PRODUCT_BUNDLE_IDENTIFIER = com.turkoglu.ezanvaktikuran` *(masaüstündeki diğer proje ile çakışmaz)*
- [x] **Adım 2 — Konum Servisinin Düzeltilmesi ve Doğrulanması (Madde 2)**
  - Android: `FUSED_PROVIDER` + paralel `GPS + NETWORK` yarışı, 30 dk konum yaşı kontrolü, API 33+ async `Geocoder` ve Türkiye il/ilçe temizliği yapıldı
  - iOS: `CLLocationManager` ve `delegate` strong referans düzeltmesi + tek akışlı izin/konum yönetimi yapıldı
  - Ortak: `OfflinePrayerTimeCalculator` dinamik `TimeZone.offsetAt` saat dilimi düzeltmesi yapıldı
- [x] **Adım 3 — Kaydırmasız 6 Ana Vakit + Ek Vakitler (Madde 4)**
  - Ana sayfada yatay kaydırma kaldırılıp 6 ana vakit 3×2 tam görünür grid'e alındı
  - `TimingsDto`, `PrayerTimeEntity` (Room v2) ve `OfflinePrayerTimeCalculator`'a `midnight`, `firstThird`, `lastThird`, İşrak/Duhâ, İstivâ Kerahat, Evvâbîn ve Teheccüd eklendi
  - Ana ekranda açılıp kapanabilen "Diğer Vakitler" kartı eklendi
- [x] **Adım 4 — Modern Aylık İmsakiye Ekranı (Madde 6)**
  - Eski `AlertDialog` kaldırılıp tam ekran `MonthlyPrayerTimesScreen` oluşturuldu
  - Sabit tablo başlığı, bugüne otomatik kaydırma, Cuma vurgusu, Hicrî gün ve satır içi ek vakit detayı eklendi
- [x] **Adım 5 — "Günün Okuması" Alışkanlık Sayfası (Madde 5)**
  - 20 konunun tamamına ait Arapça + Diyanet Türkçe ayetler `DailyReadingAyahSeed` ile %100 çevrimdışı eklendi
  - Kur'an Ayetleri + Tefsir + Bağlamlı Hadis 3 adımlı `DailyReadingScreen` oluşturuldu
  - Alev/ateş ikonu olmadan Haftalık 7 Halka (`WeeklyReadingDotsStrip`) + Room `daily_reading_logs` ile istikrar takibi eklendi
- [x] **Adım 6 — Logo Tasarımı, Uygulama İkonları ve Splash Screen (Madde 1)**
  - Konsept 1 (Minimal Açık Kur'an + Kubbe & Hilal) tüm Android mipmap + Adaptive Icon + iOS 1024×1024 AppIcon olarak eklendi
  - Android native cold-start Splash Theme (`Theme.EzanVakti.Splash`), iOS `LaunchBackground` (#0F4D3A) ve animasyonlu Compose `SplashScreen` eklendi
  - *(Mağaza ekran görüntüleri ve 1024×500 kapak görseli en son yayın aşamasında alınacak)*
- [x] **Adım 7 — IslamHouse / QuranEnc / HadeethEnc Tam Çevrimdışı Veri Entegrasyonu**
  - `scripts/update_islamic_content.ps1` ile resmi QuranEnc (`turkish_shahin` v1.0.1 + `turkish_mokhtasar` v1.1.0 — **6.236 ayet**) ve HadeethEnc (**144 Türkçe açıklamalı hadis**) indirildi ve `composeResources/files/` içine gömüldü
  - Room v3 + `DatabaseSeeder` ile 114 surenin tamamı + ayet-ayet el-Muhtasar Tefsiri + 169 toplam hadis %100 internetsiz çalışır hale getirildi
  - 5 lisans şartı eksiksiz uygulandı (metinler birebir, her ekranda kaynak/sürüm etiketi, Ayarlar'da "Kaynaklar ve Lisanslar", tamamen ücretsiz)
- [x] **Adım 8 — Widget Sistemi ve Bildirimler (Madde 8)**
  - Ortak KMP `WidgetSnapshot` + `WidgetAndNotificationBridge` oluşturuldu
  - **Android 3 Ana Ekran / Kilit Ekranı Widget'ı (`home_screen|keyguard`):** `2×2` Kompakt Sayaç, `4×2` 6 Vakit Şeridi, `4×2` Günün Ayeti & Vakit
  - **Android Bildirim Çubuğu & Kilit Ekranı Canlı Widget'ı:** Özel `RemoteViews` ongoing notification (`VISIBILITY_PUBLIC` + pil dostu `Chronometer` + 6 vakit + Günün Ayeti) + Ayarlar'da aç/kapa ve `POST_NOTIFICATIONS` izni
  - **Vakit & 15 dk Öncesi Hatırlatma Alarmları:** Android `AlarmManager` + `PrayerAlarmReceiver` + `BootCompletedReceiver` / iOS `UNUserNotificationCenter`
  - **iOS WidgetKit Kodu:** `iosApp/PrayerWidgets/EzanVaktiWidgets.swift` hazırlandı (`.accessoryRectangular` Günün Ayeti + `.accessoryCircular` + `.accessoryInline` + `systemSmall`/`systemMedium`, App Group `group.com.turkoglu.ezanvaktikuran`)
- [ ] **Adım 9 — Yayınlama Hazırlığı (Play Store & App Store)**
  - Play Store ekran görüntüleri & 1024×500 kapak görseli, Release Signing keystore + AAB, gizlilik politikası sayfası
  - App Store `TEAM_ID`, Xcode'da `PrayerWidgets` target ekleme, App Group açma, Xcode Archive & TestFlight yayını

---

## 4. Yeni Sohbet İçin Hızlı Başlangıç Notu

- **Önemli Build Notu:** Android Studio'da Gradle JDK mutlaka **Java 21** (veya **17**) seçili olmalı (Gradle `8.14.3` Java 25 desteklemez).
- **Doğrulama Komutu:** Her adım sonunda şu komutla KMP metadata, Android Debug/Release (R8) ve tüm birim testler doğrulanmalı:
  ```powershell
  .\gradlew.bat :composeApp:compileCommonMainKotlinMetadata :composeApp:assembleDebug :composeApp:assembleRelease :composeApp:testDebugUnitTest --no-daemon
  ```
