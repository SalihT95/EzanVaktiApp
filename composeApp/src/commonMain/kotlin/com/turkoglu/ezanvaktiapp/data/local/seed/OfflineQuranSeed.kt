package com.turkoglu.ezanvaktiapp.data.local.seed

import com.turkoglu.ezanvaktiapp.data.local.entity.QuranAyahEntity
import com.turkoglu.ezanvaktiapp.data.local.entity.QuranSurahEntity

object OfflineQuranSeed {

    private val offlineSurahNumbers = setOf(
        1, 93, 94, 95, 97, 99, 103, 105, 106, 107, 108, 109, 110, 111, 112, 113, 114
    )

    val surahs: List<QuranSurahEntity> = listOf(
        surah(1, "الفاتحة", "Fâtiha", "Açılış", 7, "Mekkî", 1),
        surah(2, "البقرة", "Bakara", "İnek", 286, "Medenî", 1),
        surah(3, "آل عمران", "Âl-i İmrân", "İmrân Ailesi", 200, "Medenî", 3),
        surah(4, "النساء", "Nisâ", "Kadınlar", 176, "Medenî", 4),
        surah(5, "المائدة", "Mâide", "Sofra", 120, "Medenî", 6),
        surah(6, "الأنعام", "En'âm", "En'âm", 165, "Mekkî", 7),
        surah(7, "الأعراف", "A'râf", "Yüksek Yerler", 206, "Mekkî", 8),
        surah(8, "الأنفال", "Enfâl", "Ganimetler", 75, "Medenî", 9),
        surah(9, "التوبة", "Tevbe", "Tövbe", 129, "Medenî", 10),
        surah(10, "يونس", "Yûnus", "Hz. Yûnus", 109, "Mekkî", 11),
        surah(11, "هود", "Hûd", "Hz. Hûd", 123, "Mekkî", 11),
        surah(12, "يوسف", "Yûsuf", "Hz. Yûsuf", 111, "Mekkî", 12),
        surah(13, "الرعد", "Ra'd", "Gök Gürültüsü", 43, "Medenî", 13),
        surah(14, "إبراهيم", "İbrâhîm", "Hz. İbrâhim", 52, "Mekkî", 13),
        surah(15, "الحجر", "Hicr", "Hicr Bölgesi", 99, "Mekkî", 14),
        surah(16, "النحل", "Nahl", "Bal Arısı", 128, "Mekkî", 14),
        surah(17, "الإسراء", "İsrâ", "Gece Yürüyüşü", 111, "Mekkî", 15),
        surah(18, "الكهف", "Kehf", "Mağara", 110, "Mekkî", 15),
        surah(19, "مريم", "Meryem", "Hz. Meryem", 98, "Mekkî", 16),
        surah(20, "طه", "Tâhâ", "Tâ-Hâ", 135, "Mekkî", 16),
        surah(21, "الأنبياء", "Enbiyâ", "Peygamberler", 112, "Mekkî", 17),
        surah(22, "الحج", "Hac", "Hac İbadeti", 78, "Medenî", 17),
        surah(23, "المؤمنون", "Mü'minûn", "Müminler", 118, "Mekkî", 18),
        surah(24, "النور", "Nûr", "Işık / Nûr", 64, "Medenî", 18),
        surah(25, "الفرقان", "Furkân", "Hakkı Batıldan Ayıran", 77, "Mekkî", 18),
        surah(26, "الشعراء", "Şuarâ", "Şairler", 227, "Mekkî", 19),
        surah(27, "النمل", "Neml", "Karınca", 93, "Mekkî", 19),
        surah(28, "القصص", "Kasas", "Kıssalar", 88, "Mekkî", 20),
        surah(29, "العنكبوت", "Ankebût", "Örümcek", 69, "Mekkî", 20),
        surah(30, "الروم", "Rûm", "Bizanslılar", 60, "Mekkî", 21),
        surah(31, "لقمان", "Lokmân", "Hz. Lokmân", 34, "Mekkî", 21),
        surah(32, "السجدة", "Secde", "Secde", 30, "Mekkî", 21),
        surah(33, "الأحزاب", "Ahzâb", "Gruplar", 73, "Medenî", 21),
        surah(34, "سبأ", "Sebe'", "Sebe' Kavmi", 54, "Mekkî", 22),
        surah(35, "فاطر", "Fâtır", "Yaratan", 45, "Mekkî", 22),
        surah(36, "يس", "Yâsîn", "Yâ-Sîn", 83, "Mekkî", 22),
        surah(37, "الصافات", "Sâffât", "Saf Tutanlar", 182, "Mekkî", 23),
        surah(38, "ص", "Sâd", "Sâd", 88, "Mekkî", 23),
        surah(39, "الزمر", "Zümer", "Topluluklar", 75, "Mekkî", 23),
        surah(40, "غافر", "Mü'min", "İnanan / Bağışlayan", 85, "Mekkî", 24),
        surah(41, "فصلت", "Fussilet", "Açıklanmış", 54, "Mekkî", 24),
        surah(42, "الشورى", "Şûrâ", "Danışma", 53, "Mekkî", 25),
        surah(43, "الزخرف", "Zuhruf", "Mücevher", 89, "Mekkî", 25),
        surah(44, "الدخان", "Duhân", "Duman", 59, "Mekkî", 25),
        surah(45, "الجاثية", "Câsiye", "Diz Çökenler", 37, "Mekkî", 25),
        surah(46, "الأحقاف", "Ahkâf", "Kum Tepeleri", 35, "Mekkî", 26),
        surah(47, "محمد", "Muhammed", "Hz. Muhammed", 38, "Medenî", 26),
        surah(48, "الفتح", "Fetih", "Fetih", 29, "Medenî", 26),
        surah(49, "الحجرات", "Hucurât", "Odalar", 18, "Medenî", 26),
        surah(50, "ق", "Kâf", "Kâf", 45, "Mekkî", 26),
        surah(51, "الذاريات", "Zâriyât", "Savuran Rüzgârlar", 60, "Mekkî", 26),
        surah(52, "الطور", "Tûr", "Tûr Dağı", 49, "Mekkî", 27),
        surah(53, "النجم", "Necm", "Yıldız", 62, "Mekkî", 27),
        surah(54, "القمر", "Kamer", "Ay", 55, "Mekkî", 27),
        surah(55, "الرحمن", "Rahmân", "Çok Merhametli", 78, "Medenî", 27),
        surah(56, "الواقعة", "Vâkıa", "Kıyamet Olayı", 96, "Mekkî", 27),
        surah(57, "الحديد", "Hadîd", "Demir", 29, "Medenî", 27),
        surah(58, "المجادلة", "Mücâdele", "Tartışma", 22, "Medenî", 28),
        surah(59, "الحشر", "Haşr", "Toplanma", 24, "Medenî", 28),
        surah(60, "الممتحنة", "Mümtehine", "İmtihan Edilen", 13, "Medenî", 28),
        surah(61, "الصف", "Saf", "Sıra / Saf", 14, "Medenî", 28),
        surah(62, "الجمعة", "Cuma", "Cuma Günü", 11, "Medenî", 28),
        surah(63, "المنافقون", "Münâfikûn", "Münafıklar", 11, "Medenî", 28),
        surah(64, "التغابن", "Teğâbün", "Aldanma", 18, "Medenî", 28),
        surah(65, "الطلاق", "Talâk", "Boşanma", 12, "Medenî", 28),
        surah(66, "التحريم", "Tahrîm", "Haram Kılma", 12, "Medenî", 28),
        surah(67, "الملك", "Mülk", "Hükümranlık", 30, "Mekkî", 29),
        surah(68, "القلم", "Kalem", "Kalem", 52, "Mekkî", 29),
        surah(69, "الحاقة", "Hâkka", "Gerçekleşecek Olan", 52, "Mekkî", 29),
        surah(70, "المعارج", "Meâric", "Yükselme Yolları", 44, "Mekkî", 29),
        surah(71, "نوح", "Nûh", "Hz. Nûh", 28, "Mekkî", 29),
        surah(72, "الجن", "Cin", "Cinler", 28, "Mekkî", 29),
        surah(73, "المزمل", "Müzzemmil", "Örtünüp Bürünen", 20, "Mekkî", 29),
        surah(74, "المدثر", "Müddessir", "Bürünen", 56, "Mekkî", 29),
        surah(75, "القيامة", "Kıyâmet", "Kıyamet", 40, "Mekkî", 29),
        surah(76, "الإنسان", "İnsân", "İnsan", 31, "Medenî", 29),
        surah(77, "المرسلات", "Mürselât", "Gönderilenler", 50, "Mekkî", 29),
        surah(78, "النبأ", "Nebe'", "Büyük Haber", 40, "Mekkî", 30),
        surah(79, "النازعات", "Nâziât", "Söküp Çıkaranlar", 46, "Mekkî", 30),
        surah(80, "عبس", "Abese", "Yüzünü Ekşitti", 42, "Mekkî", 30),
        surah(81, "التكوير", "Tekvîr", "Dürülüp Bükülme", 29, "Mekkî", 30),
        surah(82, "الانفطار", "İnfitâr", "Yarılma", 19, "Mekkî", 30),
        surah(83, "المطففين", "Mutaffifîn", "Ölçüde Hile Yapanlar", 36, "Mekkî", 30),
        surah(84, "الانشقاق", "İnşikâk", "Yarılma", 25, "Mekkî", 30),
        surah(85, "البروج", "Burûc", "Burçlar", 22, "Mekkî", 30),
        surah(86, "الطارق", "Târık", "Gece Gelen Yıldız", 17, "Mekkî", 30),
        surah(87, "الأعلى", "A'lâ", "En Yüce", 19, "Mekkî", 30),
        surah(88, "الغاشية", "Gâşiye", "Kaplayan", 26, "Mekkî", 30),
        surah(89, "الفجر", "Fecr", "Tan Yeri", 30, "Mekkî", 30),
        surah(90, "البلد", "Beled", "Şehir", 20, "Mekkî", 30),
        surah(91, "الشمس", "Şems", "Güneş", 15, "Mekkî", 30),
        surah(92, "الليل", "Leyl", "Gece", 21, "Mekkî", 30),
        surah(93, "الضحى", "Duhâ", "Kuşluk Vakti", 11, "Mekkî", 30),
        surah(94, "الشرح", "İnşirâh", "Göğsün Ferahlaması", 8, "Mekkî", 30),
        surah(95, "التين", "Tîn", "İncir", 8, "Mekkî", 30),
        surah(96, "العلق", "Alak", "Alak / Oku", 19, "Mekkî", 30),
        surah(97, "القدر", "Kadir", "Kadir Gecesi", 5, "Mekkî", 30),
        surah(98, "البينة", "Beyyine", "Apaçık Delil", 8, "Medenî", 30),
        surah(99, "الزلزلة", "Zilzâl", "Deprem", 8, "Medenî", 30),
        surah(100, "العاديات", "Âdiyât", "Koşan Atlar", 11, "Mekkî", 30),
        surah(101, "القارعة", "Kâria", "Kapıyı Çalan Kıyamet", 11, "Mekkî", 30),
        surah(102, "التكاثر", "Tekâsür", "Çoğaltma Yarışı", 8, "Mekkî", 30),
        surah(103, "العصر", "Asr", "Zaman / İkindi", 3, "Mekkî", 30),
        surah(104, "الهمزة", "Hümeze", "Dedikoducu", 9, "Mekkî", 30),
        surah(105, "الفيل", "Fîl", "Fil Olayı", 5, "Mekkî", 30),
        surah(106, "قريش", "Kureyş", "Kureyş Kabilesi", 4, "Mekkî", 30),
        surah(107, "الماعون", "Mâûn", "Yardımlaşma", 7, "Mekkî", 30),
        surah(108, "الكوثر", "Kevser", "Bol Nimet", 3, "Mekkî", 30),
        surah(109, "الكافرون", "Kâfirûn", "İnkârcılar", 6, "Mekkî", 30),
        surah(110, "النصر", "Nasr", "Yardım", 3, "Medenî", 30),
        surah(111, "المسد", "Tebbet", "Alev / Mesed", 5, "Mekkî", 30),
        surah(112, "الإخلاص", "İhlâs", "Samimiyet / Tevhid", 4, "Mekkî", 30),
        surah(113, "الفلق", "Felak", "Sabah Aydınlığı", 5, "Mekkî", 30),
        surah(114, "الناس", "Nâs", "İnsanlar", 6, "Mekkî", 30)
    )

    val bundledAyahs: List<QuranAyahEntity> = listOf(
        // 1. FÂTİHA
        ayah(1, 1, 1, "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", "Rahmân ve Rahîm olan Allah'ın adıyla.", 1, 1),
        ayah(2, 1, 2, "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ", "Hamd, âlemlerin Rabbi Allah'a mahsustur.", 1, 1),
        ayah(3, 1, 3, "ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", "O, Rahmân'dır ve Rahîm'dir.", 1, 1),
        ayah(4, 1, 4, "مَٰلِكِ يَوْمِ ٱلدِّينِ", "Ceza ve hesap gününün mâlikidir.", 1, 1),
        ayah(5, 1, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "(Rabbimiz!) Yalnız sana ibadet eder ve yalnız senden yardım dileriz.", 1, 1),
        ayah(6, 1, 6, "ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ", "Bizi dosdoğru yola ilet.", 1, 1),
        ayah(7, 1, 7, "صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ", "Kendilerine nimet verdiklerinin yoluna; gazaba uğramışların ve sapmışların yoluna değil.", 1, 1),

        // 93. DUHÂ
        ayah(6080, 93, 1, "وَٱلضُّحَىٰ", "Kuşluk vaktine andolsun,", 30, 596),
        ayah(6081, 93, 2, "وَٱلَّيْلِ إِذَا سَجَىٰ", "Karanlığı çöktüğü vakit geceye andolsun ki,", 30, 596),
        ayah(6082, 93, 3, "مَا وَدَّعَكَ رَبُّكَ وَمَا قَلَىٰ", "Rabbin seni terk etmedi, sana darılmadı da.", 30, 596),
        ayah(6083, 93, 4, "وَلَلْءَاخِرَةُ خَيْرٌ لَّكَ مِنَ ٱلْأُولَىٰ", "Şüphesiz senin için sonu, başlangıcından (âhiret dünyadan) daha hayırlıdır.", 30, 596),
        ayah(6084, 93, 5, "وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ", "Rabbin sana elbette verecek ve sen de hoşnut olacaksın.", 30, 596),
        ayah(6085, 93, 6, "أَلَمْ يَجِدْكَ يَتِيمًا فَـَٔاوَىٰ", "Seni yetim bulup da barındırmadı mı?", 30, 596),
        ayah(6086, 93, 7, "وَوَجَدَكَ ضَآلًّا فَهَدَىٰ", "Seni yolunu arar halde bulup doğru yola iletmedi mi?", 30, 596),
        ayah(6087, 93, 8, "وَوَجَدَكَ عَآئِلًا فَأَغْنَىٰ", "Seni yoksul bulup zenginleştirmedi mi?", 30, 596),
        ayah(6088, 93, 9, "فَأَمَّا ٱلْيَتِيمَ فَلَا تَقْهَرْ", "Öyleyse sakın yetimi ezme!", 30, 596),
        ayah(6089, 93, 10, "وَأَمَّا ٱلسَّآئِلَ فَلَا تَنْهَرْ", "El açıp isteyeni de sakın azarlama!", 30, 596),
        ayah(6090, 93, 11, "وَأَمَّا بِنِعْمَةِ رَبِّكَ فَحَدِّثْ", "Ve Rabbinin nimetini minnet ve şükranla an.", 30, 596),

        // 94. İNŞİRÂH
        ayah(6091, 94, 1, "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "Biz senin göğsünü açıp genişletmedik mi?", 30, 596),
        ayah(6092, 94, 2, "وَوَضَعْنَا عَنكَ وِزْرَكَ", "Üzerinden yükünü indirmedik mi?", 30, 596),
        ayah(6093, 94, 3, "ٱلَّذِىٓ أَنقَضَ ظَهْرَكَ", "O yük ki senin belini bükmüştü.", 30, 596),
        ayah(6094, 94, 4, "وَرَفَعْنَا لَكَ ذِكْرَكَ", "Senin şanını yüceltmedik mi?", 30, 596),
        ayah(6095, 94, 5, "فَإِنَّ مَعَ ٱلْعُسْرِ يُسْرًا", "Şüphesiz güçlükle beraber bir kolaylık vardır.", 30, 596),
        ayah(6096, 94, 6, "إِنَّ مَعَ ٱلْعُسْرِ يُسْرًا", "Gerçekten güçlükle beraber bir kolaylık vardır.", 30, 596),
        ayah(6097, 94, 7, "فَإِذَا فَرَغْتَ فَٱنصَبْ", "Öyleyse bir işi bitirince diğerine koyul.", 30, 596),
        ayah(6098, 94, 8, "وَإِلَىٰ رَبِّكَ فَٱرْغَب", "Ve ancak Rabbine yönelip yalvar.", 30, 596),

        // 95. TÎN
        ayah(6099, 95, 1, "وَٱلتِّينِ وَٱلزَّيْتُونِ", "İncire ve zeytine andolsun,", 30, 597),
        ayah(6100, 95, 2, "وَطُورِ سِينِينَ", "Sînâ dağına,", 30, 597),
        ayah(6101, 95, 3, "وَهَٰذَا ٱلْبَلَدِ ٱلْأَمِينِ", "Ve şu güvenli beldeye (Mekke'ye) andolsun ki,", 30, 597),
        ayah(6102, 95, 4, "لَقَدْ خَلَقْنَا ٱلْإِنسَٰنَ فِىٓ أَحْسَنِ تَقْوِيمٍ", "Biz insanı en güzel biçimde yarattık.", 30, 597),
        ayah(6103, 95, 5, "ثُمَّ رَدَدْنَٰهُ أَسْفَلَ سَٰفِلِينَ", "Sonra onu aşağıların aşağısına indirdik.", 30, 597),
        ayah(6104, 95, 6, "إِلَّا ٱلَّذِينَ ءَامَنُوا۟ وَعَمِلُوا۟ ٱلصَّٰلِحَٰتِ فَلَهُمْ أَجْرٌ غَيْرُ مَمْنُونٍ", "Ancak iman edip salih amel işleyenler başka; onlar için kesintisiz bir mükâfat vardır.", 30, 597),
        ayah(6105, 95, 7, "فَمَا يُكَذِّبُكَ بَعْدُ بِٱلدِّينِ", "Artık bundan sonra sana hesap gününü ne yalanlatabilir?", 30, 597),
        ayah(6106, 95, 8, "أَلَيْسَ ٱللَّهُ بِأَحْكَمِ ٱلْحَٰكِمِينَ", "Allah hüküm verenlerin en adaletlisi değil midir?", 30, 597),

        // 97. KADİR
        ayah(6126, 97, 1, "إِنَّآ أَنزَلْنَٰهُ فِى لَيْلَةِ ٱلْقَدْرِ", "Şüphesiz biz onu (Kur'an'ı) Kadir gecesinde indirdik.", 30, 598),
        ayah(6127, 97, 2, "وَمَآ أَدْرَىٰكَ مَا لَيْلَةُ ٱلْقَدْرِ", "Kadir gecesinin ne olduğunu sen ne bileceksin!", 30, 598),
        ayah(6128, 97, 3, "لَيْلَةُ ٱلْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ", "Kadir gecesi bin aydan daha hayırlıdır.", 30, 598),
        ayah(6129, 97, 4, "تَنَزَّلُ ٱلْمَلَٰٓئِكَةُ وَٱلرُّوحُ فِيهَا بِإِذْنِ رَبِّهِم مِّن كُلِّ أَمْرٍ", "Melekler ve Ruh (Cebrâil) o gecede Rablerinin izniyle her türlü iş için iner de iner.", 30, 598),
        ayah(6130, 97, 5, "سَلَٰمٌ هِىَ حَتَّىٰ مَطْلَعِ ٱلْفَجْرِ", "O gece tan yerinin ağarmasına kadar bir esenliktir.", 30, 598),

        // 99. ZİLZÂL
        ayah(6139, 99, 1, "إِذَا زُلْزِلَتِ ٱلْأَرْضُ زِلْزَالَهَا", "Yer o şiddetli sarsıntısıyla sarsıldığı,", 30, 599),
        ayah(6140, 99, 2, "وَأَخْرَجَتِ ٱلْأَرْضُ أَثْقَالَهَا", "Yer ağırlıklarını dışarı çıkardığı,", 30, 599),
        ayah(6141, 99, 3, "وَقَالَ ٱلْإِنسَٰنُ مَا لَهَا", "Ve insan 'Buna ne oluyor?' dediği zaman,", 30, 599),
        ayah(6142, 99, 4, "يَوْمَئِذٍ تُحَدِّثُ أَخْبَارَهَا", "İşte o gün yer, bütün haberlerini anlatır.", 30, 599),
        ayah(6143, 99, 5, "بِأَنَّ رَبَّكَ أَوْحَىٰ لَهَا", "Çünkü Rabbin ona öyle vahyetmiştir.", 30, 599),
        ayah(6144, 99, 6, "يَوْمَئِذٍ يَصْدُرُ ٱلنَّاسُ أَشْتَاتًا لِّيُرَوْا۟ أَعْمَٰلَهُمْ", "O gün insanlar amellerinin kendilerine gösterilmesi için bölük bölük kabirlerinden çıkarlar.", 30, 599),
        ayah(6145, 99, 7, "فَمَن يَعْمَلْ مِثْقَالَ ذَرَّةٍ خَيْرًا يَرَهُۥ", "Kim zerre miktarı hayır yapmışsa onu görür.", 30, 599),
        ayah(6146, 99, 8, "وَمَن يَعْمَلْ مِثْقَالَ ذَرَّةٍ شَرًّا يَرَهُۥ", "Kim de zerre miktarı şer işlemişse onu görür.", 30, 599),

        // 103. ASR
        ayah(6177, 103, 1, "وَٱلْعَصْرِ", "Asra (zamana) andolsun ki,", 30, 601),
        ayah(6178, 103, 2, "إِنَّ ٱلْإِنسَٰنَ لَفِى خُسْرٍ", "İnsan gerçekten ziyan içindedir.", 30, 601),
        ayah(6179, 103, 3, "إِلَّا ٱلَّذِينَ ءَامَنُوا۟ وَعَمِلُوا۟ ٱلصَّٰلِحَٰتِ وَتَوَاصَوْا۟ بِٱلْحَقِّ وَتَوَاصَوْا۟ بِٱلصَّبْرِ", "Ancak iman edip salih amel işleyenler, birbirlerine hakkı tavsiye edenler ve birbirlerine sabrı tavsiye edenler başka.", 30, 601),

        // 105. FÎL
        ayah(6189, 105, 1, "أَلَمْ تَرَ كَيْفَ فَعَلَ رَبُّكَ بِأَصْحَٰبِ ٱلْفِيلِ", "Rabbinin fil sahiplerine ne yaptığını görmedin mi?", 30, 601),
        ayah(6190, 105, 2, "أَلَمْ يَجْعَلْ كَيْدَهُمْ فِى تَضْلِيلٍ", "Onların tuzaklarını boşa çıkarmadı mı?", 30, 601),
        ayah(6191, 105, 3, "وَأَرْسَلَ عَلَيْهِمْ طَيْرًا أَبَابِيلَ", "Üzerlerine sürü sürü kuşlar gönderdi.", 30, 601),
        ayah(6192, 105, 4, "تَرْمِيهِم بِحِجَارَةٍ مِّن سِجِّيلٍ", "Onlara pişkin tuğladan taşlar atıyorlardı.", 30, 601),
        ayah(6193, 105, 5, "فَجَعَلَهُمْ كَعَصْفٍ مَّأْكُولٍ", "Böylece Allah onları yenilip çiğnenmiş ekin yaprağına çevirdi.", 30, 601),

        // 106. KUREYŞ
        ayah(6194, 106, 1, "لِإِيلَٰفِ قُرَيْشٍ", "Kureyş'in güven ve esenliği,", 30, 602),
        ayah(6195, 106, 2, "إِۦلَٰفِهِمْ رِحْلَةَ ٱلشِّتَآءِ وَٱلصَّيْفِ", "Kış ve yaz yolculuklarına alışmaları sebebiyle,", 30, 602),
        ayah(6196, 106, 3, "فَلْيَعْبُدُوا۟ رَبَّ هَٰذَا ٱلْبَيْتِ", "Bu Beyt'in (Kâbe'nin) Rabbine kulluk etsinler.", 30, 602),
        ayah(6197, 106, 4, "ٱلَّذِىٓ أَطْعَمَهُم مِّن جُوعٍ وَءَامَنَهُم مِّنْ خَوْفٍ", "O ki onları açlıktan kurtarıp doyurdu ve korkudan emin kıldı.", 30, 602),

        // 107. MÂÛN
        ayah(6198, 107, 1, "أَرَءَيْتَ ٱلَّذِى يُكَذِّبُ بِٱلدِّينِ", "Hesap ve ceza gününü yalanlayanı gördün mü?", 30, 602),
        ayah(6199, 107, 2, "فَذَٰلِكَ ٱلَّذِى يَدُعُّ ٱلْيَتِيمَ", "İşte o, yetimi itip kakan,", 30, 602),
        ayah(6200, 107, 3, "وَلَا يَحُضُّ عَلَىٰ طَعَامِ ٱلْمِسْكِينِ", "Yoksulu doyurmaya önayak olmayan kimsedir.", 30, 602),
        ayah(6201, 107, 4, "فَوَيْلٌ لِّلْمُصَلِّينَ", "Yazıklar olsun o namaz kılanlara ki,", 30, 602),
        ayah(6202, 107, 5, "ٱلَّذِينَ هُمْ عَن صَلَاتِهِمْ سَاهُونَ", "Onlar namazlarından gâfildirler.", 30, 602),
        ayah(6203, 107, 6, "ٱلَّذِينَ هُمْ يُرَآءُونَ", "Onlar gösteriş yaparlar.", 30, 602),
        ayah(6204, 107, 7, "وَيَمْنَعُونَ ٱلْمَاعُونَ", "Ve en küçük yardıma bile engel olurlar.", 30, 602),

        // 108. KEVSER
        ayah(6205, 108, 1, "إِنَّآ أَعْطَيْنَٰكَ ٱلْكَوْثَرَ", "Şüphesiz biz sana Kevser'i (bol nimeti) verdik.", 30, 602),
        ayah(6206, 108, 2, "فَصَلِّ لِرَبِّكَ وَٱنْحَرْ", "Öyleyse Rabbin için namaz kıl ve kurban kes.", 30, 602),
        ayah(6207, 108, 3, "إِنَّ شَانِئَكَ هُوَ ٱلْأَبْتَرُ", "Asıl soyu kesik olan, sana kin besleyendir.", 30, 602),

        // 109. KÂFİRÛN
        ayah(6208, 109, 1, "قُلْ يَٰٓأَيُّهَا ٱلْكَٰفِرُونَ", "De ki: Ey kâfirler!", 30, 603),
        ayah(6209, 109, 2, "لَآ أَعْبُدُ مَا تَعْبُدُونَ", "Ben sizin kulluk ettiklerinize kulluk etmem.", 30, 603),
        ayah(6210, 109, 3, "وَلَآ أَنتُمْ عَٰبِدُونَ مَآ أَعْبُدُ", "Siz de benim kulluk ettiğime kulluk edecek değilsiniz.", 30, 603),
        ayah(6211, 109, 4, "وَلَآ أَنَا۠ عَابِدٌ مَّا عَبَدتُّمْ", "Ben sizin taptıklarınıza tapacak değilim.", 30, 603),
        ayah(6212, 109, 5, "وَلَآ أَنتُمْ عَٰبِدُونَ مَآ أَعْبُدُ", "Siz de benim kulluk ettiğime kulluk edecek değilsiniz.", 30, 603),
        ayah(6213, 109, 6, "لَكُمْ دِينُكُمْ وَلِىَ دِينِ", "Sizin dininiz size, benim dinim banadır.", 30, 603),

        // 110. NASR
        ayah(6214, 110, 1, "إِذَا جَآءَ نَصْرُ ٱللَّهِ وَٱلْفَتْحُ", "Allah'ın yardımı ve fetih geldiği,", 30, 603),
        ayah(6215, 110, 2, "وَرَأَيْتَ ٱلنَّاسَ يَدْخُلُونَ فِى دِينِ ٱللَّهِ أَفْوَاجًا", "İnsanların bölük bölük Allah'ın dinine girdiklerini gördüğün zaman,", 30, 603),
        ayah(6216, 110, 3, "فَسَبِّحْ بِحَمْدِ رَبِّكَ وَٱسْتَغْفِرْهُ إِنَّهُۥ كَانَ تَوَّابًا", "Rabbini hamd ile tesbih et ve O'ndan bağışlanma dile. Şüphesiz O, tövbeleri çok kabul edendir.", 30, 603),

        // 111. TEBBET
        ayah(6217, 111, 1, "تَبَّتْ يَدَآ أَبِى لَهَبٍ وَتَبَّ", "Ebû Leheb'in elleri kurusun; zaten kurudu da!", 30, 603),
        ayah(6218, 111, 2, "مَآ أَغْنَىٰ عَنْهُ مَالُهُۥ وَمَا كَسَبَ", "Ne malı ne de kazandıkları ona fayda verdi.", 30, 603),
        ayah(6219, 111, 3, "سَيَصْلَىٰ نَارًا ذَاتَ لَهَبٍ", "O, alevli bir ateşe girecektir.", 30, 603),
        ayah(6220, 111, 4, "وَٱمْرَأَتُهُۥ حَمَّالَةَ ٱلْحَطَبِ", "Odun taşıyıcısı olarak karısı da (ateşe girecektir).", 30, 603),
        ayah(6221, 111, 5, "فِى جِيدِهَا حَبْلٌ مِّن مَّسَدٍ", "Boynunda hurma lifinden bükülmüş bir ip olduğu halde.", 30, 603),

        // 112. İHLÂS
        ayah(6222, 112, 1, "قُلْ هُوَ ٱللَّهُ أَحَدٌ", "De ki: O, Allah'tır, bir tektir.", 30, 604),
        ayah(6223, 112, 2, "ٱللَّهُ ٱلصَّمَدُ", "Allah Samed'dir (her şey O'na muhtaçtır, O hiçbir şeye muhtaç değildir).", 30, 604),
        ayah(6224, 112, 3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "O doğurmamıştır ve doğurulmamıştır.", 30, 604),
        ayah(6225, 112, 4, "وَلَمْ يَكُن لَّهُۥ كُفُوًا أَحَدٌ", "Hiçbir şey O'na denk ve benzer değildir.", 30, 604),

        // 113. FELAK
        ayah(6226, 113, 1, "قُلْ أَعُوذُ بِرَبِّ ٱلْفَلَقِ", "De ki: Sabahın Rabbine sığınırım,", 30, 604),
        ayah(6227, 113, 2, "مِن شَرِّ مَا خَلَقَ", "Yarattığı şeylerin şerrinden,", 30, 604),
        ayah(6228, 113, 3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "Karanlığı çöktüğü zaman gecenin şerrinden,", 30, 604),
        ayah(6229, 113, 4, "وَمِن شَرِّ ٱلنَّفَّٰثَٰتِ فِى ٱلْعُقَدِ", "Düğümlere üfleyenlerin şerrinden,", 30, 604),
        ayah(6230, 113, 5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "Ve haset ettiği zaman hasetçinin şerrinden.", 30, 604),

        // 114. NÂS
        ayah(6231, 114, 1, "قُلْ أَعُوذُ بِرَبِّ ٱلنَّاسِ", "De ki: İnsanların Rabbine sığınırım,", 30, 604),
        ayah(6232, 114, 2, "مَلِكِ ٱلنَّاسِ", "İnsanların hükümdarına,", 30, 604),
        ayah(6233, 114, 3, "إِلَٰهِ ٱلنَّاسِ", "İnsanların ilâhına;", 30, 604),
        ayah(6234, 114, 4, "مِن شَرِّ ٱلْوَسْوَاسِ ٱلْخَنَّاسِ", "Sinsice kalbe vesvese verenin şerrinden,", 30, 604),
        ayah(6235, 114, 5, "ٱلَّذِى يُوَسْوِسُ فِى صُدُورِ ٱلنَّاسِ", "Ki o, insanların göğüslerine vesvese verir;", 30, 604),
        ayah(6236, 114, 6, "مِنَ ٱلْجِنَّةِ وَٱلنَّاسِ", "Gerek cinlerden gerek insanlardan.", 30, 604)
    )

    private fun surah(
        number: Int,
        arabic: String,
        turkish: String,
        meaning: String,
        ayahCount: Int,
        revelationType: String,
        juzNumber: Int
    ) = QuranSurahEntity(
        number = number,
        arabicName = arabic,
        turkishName = turkish,
        meaning = meaning,
        ayahCount = ayahCount,
        revelationType = revelationType,
        juzNumber = juzNumber,
        isOfflineAvailable = number in offlineSurahNumbers
    )

    private fun ayah(
        numberInQuran: Int,
        surahNumber: Int,
        numberInSurah: Int,
        arabic: String,
        turkish: String,
        juz: Int,
        page: Int
    ) = QuranAyahEntity(
        numberInQuran = numberInQuran,
        surahNumber = surahNumber,
        numberInSurah = numberInSurah,
        arabicText = arabic,
        turkishText = turkish,
        juz = juz,
        page = page
    )
}
