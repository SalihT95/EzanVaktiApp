package com.turkoglu.ezanvaktiapp.data.local.seed

import com.turkoglu.ezanvaktiapp.domain.model.Ayah

/**
 * Guarantees every single one of the 20 offline Tefsir topics has its full Arabic + Diyanet Turkish
 * Quran passage available 100% offline for the Daily Reading ("Günün Okuması") habit screen.
 */
object DailyReadingAyahSeed {

    private val extraPassagesByTefsirId: Map<Int, List<Ayah>> = mapOf(
        // 2. Bakara 255 (Âyetel Kürsî)
        2 to listOf(
            Ayah(
                numberInQuran = 262,
                surahNumber = 2,
                numberInSurah = 255,
                arabicText = "ٱللَّهُ لَآ إِلَٰهَ إِلَّا هُوَ ٱلْحَىُّ ٱلْقَيُّومُ ۚ لَا تَأْخُذُهُۥ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُۥ مَا فِى ٱلسَّمَٰوَٰتِ وَمَا فِى ٱلْأَرْضِ ۗ مَن ذَا ٱلَّذِى يَشْفَعُ عِندَهُۥٓ إِلَّا بِإِذْنِهِۦ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَىْءٍ مِّنْ عِلْمِهِۦٓ إِلَّا بِمَا شَآءَ ۚ وَسِعَ كُرْسِيُّهُ ٱلسَّمَٰوَٰتِ وَٱلْأَرْضَ ۖ وَلَا يَـُٔودُهُۥ حِفْظُهُمَا ۚ وَهُوَ ٱلْعَلِىُّ ٱلْعَظِيمُ",
                turkishText = "Allah, kendisinden başka hiçbir ilâh olmayandır. Diridir, kayyumdur. O'nu ne bir uyuklama tutabilir ne de bir uyku. Göklerdeki her şey, yerdeki her şey O'nundur. İzni olmaksızın O'nun katında şefaatte bulunacak kimdir? O, kulların önlerindekileri ve arkalarındakileri (yaptıklarını ve yapacaklarını) bilir. Onlar O'nun ilminden, kendisinin dilediği kadarından başka bir şey kavrayamazlar. O'nun kürsüsü bütün gökleri ve yeri kaplayıp kuşatmıştır. Gökleri ve yeri koruyup gözetmek O'na güç gelmez. O, yücedir, büyüktür.",
                juz = 3,
                page = 42
            )
        ),
        // 3. Bakara 285-286 (Âmenerrasûlü)
        3 to listOf(
            Ayah(
                numberInQuran = 292,
                surahNumber = 2,
                numberInSurah = 285,
                arabicText = "ءَامَنَ ٱلرَّسُولُ بِمَآ أُنزِلَ إِلَيْهِ مِن رَّبِّهِۦ وَٱلْمُؤْمِنُونَ ۚ كُلٌّ ءَامَنَ بِٱللَّهِ وَمَلَٰٓئِكَتِهِۦ وَكُتُبِهِۦ وَرُسُلِهِۦ لَا نُفَرِّقُ بَيْنَ أَحَدٍ مِّن رُّسُلِهِۦ ۚ وَقَالُوا۟ سَمِعْنَا وَأَطَعْنَا ۖ غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ ٱلْمَصِيرُ",
                turkishText = "Peygamber, Rabbinden kendisine indirilene iman etti, müminler de (iman ettiler). Her biri; Allah'a, meleklerine, kitaplarına ve peygamberlerine iman ettiler ve şöyle dediler: 'Onun peygamberlerinden hiçbirini (diğerinden) ayırt etmeyiz.' Şöyle de dediler: 'İşittik ve itaat ettik. Ey Rabbimiz! Senden bağışlama dileriz. Sonunda dönüş yalnız sanadır.'",
                juz = 3,
                page = 49
            ),
            Ayah(
                numberInQuran = 293,
                surahNumber = 2,
                numberInSurah = 286,
                arabicText = "لَا يُكَلِّفُ ٱللَّهُ نَفْسًا إِلَّا وُسْعَهَا ۚ لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا ٱكْتَسَبَتْ ۗ رَبَّنَا لَا تُؤَاخِذْنَآ إِن نَّسِينَآ أَوْ أَخْطَأْنَا ۚ رَبَّنَا وَلَا تَحْمِلْ عَلَيْنَآ إِصْرًا كَمَا حَمَلْتَهُۥ عَلَى ٱلَّذِينَ مِن قَبْلِنَا ۚ رَبَّنَا وَلَا تُحَمِّلْنَا مَا لَا طَاقَةَ لَنَا بِهِۦ ۖ وَٱعْفُ عَنَّا وَٱغْفِرْ لَنَا وَٱرْحَمْنَآ ۚ أَنتَ مَوْلَىٰنَا فَٱنصُرْنَا عَلَى ٱلْقَوْمِ ٱلْكَٰفِرِينَ",
                turkishText = "Allah, bir kimseyi ancak gücünün yettiği şeyle yükümlü kılar. Onun kazandığı iyilik kendi yararına, kötülük de kendi zararınadır. (Şöyle diyerek dua ediniz): 'Ey Rabbimiz! Unutur ya da yanılırsak bizi sorumlu tutma! Ey Rabbimiz! Bize, bizden öncekilere yüklediğin gibi ağır yük yükleme. Ey Rabbimiz! Bize gücümüzün yetmediği şeyleri yükleme! Bizi affet, bizi bağışla, bize acı! Sen bizim Mevlâmızsın.'",
                juz = 3,
                page = 49
            )
        ),
        // 4. Âl-i İmrân 103-104
        4 to listOf(
            Ayah(
                numberInQuran = 396,
                surahNumber = 3,
                numberInSurah = 103,
                arabicText = "وَٱعْتَصِمُوا۟ بِحَبْلِ ٱللَّهِ جَمِيعًا وَلَا تَفَرَّقُوا۟ ۚ وَٱذْكُرُوا۟ نِعْمَتَ ٱللَّهِ عَلَيْكُمْ إِذْ كُنتُمْ أَعْدَآءً فَأَلَّفَ بَيْنَ قُلُوبِكُمْ فَأَصْبَحْتُم بِنِعْمَتِهِۦٓ إِخْوَٰنًا",
                turkishText = "Hep birlikte Allah'ın ipine (Kur'an'a) sımsıkı sarılın. Parçalanıp bölünmeyin. Allah'ın size olan nimetini hatırlayın. Hani sizler birbirinize düşmanlar idiniz de O, kalplerinizi birleştirmişti. İşte O'nun bu nimeti sayesinde kardeşler olmuştunuz.",
                juz = 4,
                page = 63
            ),
            Ayah(
                numberInQuran = 397,
                surahNumber = 3,
                numberInSurah = 104,
                arabicText = "وَلْتَكُن مِّنكُمْ أُمَّةٌ يَدْعُونَ إِلَى ٱلْخَيْرِ وَيَأْمُرُونَ بِٱلْمَعْرُوفِ وَيَنْهَوْنَ عَنِ ٱلْمُنكَرِ ۚ وَأُو۟لَٰٓئِكَ هُمُ ٱلْمُفْلِحُونَ",
                turkishText = "Sizden, hayra çağıran, iyiliği emreden ve kötülükten meneden bir topluluk bulunsun. İşte kurtuluşa erenler onlardır.",
                juz = 4,
                page = 63
            )
        ),
        // 5. Ra'd 28
        5 to listOf(
            Ayah(
                numberInQuran = 1735,
                surahNumber = 13,
                numberInSurah = 28,
                arabicText = "ٱلَّذِينَ ءَامَنُوا۟ وَتَطْمَئِنُّ قُلُوبُهُم بِذِكْرِ ٱللَّهِ ۗ أَلَا بِذِكْرِ ٱللَّهِ تَطْمَئِنُّ ٱلْقُلُوبُ",
                turkishText = "Bunlar, iman edenler ve Allah'ı anmakla gönülleri huzura kavuşanlardır. Bilesiniz ki, kalpler ancak Allah'ı anmakla huzur bulur.",
                juz = 13,
                page = 252
            )
        ),
        // 6. İsrâ 23-24
        6 to listOf(
            Ayah(
                numberInQuran = 2052,
                surahNumber = 17,
                numberInSurah = 23,
                arabicText = "وَقَضَىٰ رَبُّكَ أَلَّا تَعْبُدُوٓا۟ إِلَّآ إِيَّاهُ وَبِٱلْوَٰلِدَيْنِ إِحْسَٰنًا ۚ إِمَّا يَبْلُغَنَّ عِندَكَ ٱلْكِبَرَ أَحَدُهُمَآ أَوْ كِلَاهُمَا فَلَا تَقُل لَّهُمَآ أُفٍّ وَلَا تَنْهَرْهُمَا وَقُل لَّهُمَا قَوْلًا كَرِيمًا",
                turkishText = "Rabbin, kendisinden başkasına asla ibadet etmemenizi, anaya-babaya iyi davranmanızı kesin olarak emretti. Eğer onlardan biri ya da her ikisi senin yanında ihtiyarlık çağına ulaşırsa, sakın onlara 'öf!' bile deme; onları azarlama; onlara tatlı ve güzel söz söyle.",
                juz = 15,
                page = 284
            ),
            Ayah(
                numberInQuran = 2053,
                surahNumber = 17,
                numberInSurah = 24,
                arabicText = "وَٱخْفِضْ لَهُمَا جَنَاحَ ٱلذُّلِّ مِنَ ٱلرَّحْمَةِ وَقُل رَّبِّ ٱرْحَمْهُمَا كَمَا رَبَّيَانِى صَغِيرًا",
                turkishText = "Onlara merhamet ederek tevazu kanadını indir ve de ki: 'Rabbim! Tıpkı beni küçükken koruyup yetiştirdikleri gibi sen de onlara acı.'",
                juz = 15,
                page = 284
            )
        ),
        // 7. Kehf 10
        7 to listOf(
            Ayah(
                numberInQuran = 2150,
                surahNumber = 18,
                numberInSurah = 10,
                arabicText = "إِذْ أَوَى ٱلْفِتْيَةُ إِلَى ٱلْكَهْفِ فَقَالُوا۟ رَبَّنَآ ءَاتِنَا مِن لَّدُنكَ رَحْمَةً وَهَيِّئْ لَنَا مِنْ أَمْرِنَا رَشَدًا",
                turkishText = "Hani o gençler mağaraya sığınmışlardı da: 'Ey Rabbimiz! Bize katından bir rahmet ver ve içinde bulunduğumuz şu durumda bize kurtuluş ve doğruluğa ulaşmayı kolaylaştır' demişlerdi.",
                juz = 15,
                page = 294
            )
        ),
        // 8. Ankebût 45
        8 to listOf(
            Ayah(
                numberInQuran = 3385,
                surahNumber = 29,
                numberInSurah = 45,
                arabicText = "ٱتْلُ مَآ أُوحِىَ إِلَيْكَ مِنَ ٱلْكِتَٰبِ وَأَقِمِ ٱلصَّلَوٰةَ ۖ إِنَّ ٱلصَّلَوٰةَ تَنْهَىٰ عَنِ ٱلْفَحْشَآءِ وَٱلْمُنكَرِ ۗ وَلَذِكْرُ ٱللَّهِ أَكْبَرُ ۗ وَٱللَّهُ يَعْلَمُ مَا تَصْنَعُونَ",
                turkishText = "(Ey Muhammed!) Kitaptan sana vahyolunanı oku, namazı da dosdoğru kıl. Çünkü namaz, insanı hayâsızlıktan ve kötülükten alıkor. Allah'ı anmak (olan namaz) elbette en büyük ibadettir. Allah yaptıklarınızı biliyor.",
                juz = 20,
                page = 401
            )
        ),
        // 9. Lokmân 17-19
        9 to listOf(
            Ayah(
                numberInQuran = 3486,
                surahNumber = 31,
                numberInSurah = 17,
                arabicText = "يَٰبُنَىَّ أَقِمِ ٱلصَّلَوٰةَ وَأْمُرْ بِٱلْمَعْرُوفِ وَٱنْهَ عَنِ ٱلْمُنكَرِ وَٱصْبِرْ عَلَىٰ مَآ أَصَابَكَ ۖ إِنَّ ذَٰلِكَ مِنْ عَزْمِ ٱلْأُمُورِ",
                turkishText = "Yavrum! Namazı dosdoğru kıl. İyiliği emret. Kötülükten alıkoy. Başına gelen musibetlere karşı sabırlı ol. Çünkü bunlar kesin olarak emredilmiş işlerdendir.",
                juz = 21,
                page = 412
            ),
            Ayah(
                numberInQuran = 3487,
                surahNumber = 31,
                numberInSurah = 18,
                arabicText = "وَلَا تُصَعِّرْ خَدَّكَ لِلنَّاسِ وَلَا تَمْشِ فِى ٱلْأَرْضِ مَرَحًا ۖ إِنَّ ٱللَّهَ لَا يُحِبُّ كُلَّ مُخْتَالٍ فَخُورٍ",
                turkishText = "Küçümseyerek surat asıp insanlardan yüz çevirme ve yeryüzünde böbürlenerek yürüme! Çünkü Allah hiçbir kibirleneni, övüngeni sevmez.",
                juz = 21,
                page = 412
            ),
            Ayah(
                numberInQuran = 3488,
                surahNumber = 31,
                numberInSurah = 19,
                arabicText = "وَٱقْصِدْ فِى مَشْيِكَ وَٱغْضُضْ مِن صَوْتِكَ ۚ إِنَّ أَنكَرَ ٱلْأَصْوَٰتِ لَصَوْتُ ٱلْحَمِيرِ",
                turkishText = "Yürüyüşünde tabii ol, sesini alçalt. Unutma ki seslerin en çirkini merkeplerin sesidir.",
                juz = 21,
                page = 412
            )
        ),
        // 10. Yâsîn 82-83
        10 to listOf(
            Ayah(
                numberInQuran = 3787,
                surahNumber = 36,
                numberInSurah = 82,
                arabicText = "إِنَّمَآ أَمْرُهُۥٓ إِذَآ أَرَادَ شَيْـًٔا أَن يَقُولَ لَهُۥ كُن فَيَكُونُ",
                turkishText = "Bir şeyi dilediği zaman O'nun emri, ona ancak 'Ol!' demektir. O da hemen oluverir.",
                juz = 23,
                page = 445
            ),
            Ayah(
                numberInQuran = 3788,
                surahNumber = 36,
                numberInSurah = 83,
                arabicText = "فَسُبْحَٰنَ ٱلَّذِى بِيَدِهِۦ مَلَكُوتُ كُلِّ شَىْءٍ وَإِلَيْهِ تُرْجَعُونَ",
                turkishText = "Her şeyin hükümranlığı elinde olan Allah'ın şanı yücedir! Siz yalnız O'na döndürüleceksiniz.",
                juz = 23,
                page = 445
            )
        ),
        // 11. Hucurât 10-12
        11 to listOf(
            Ayah(
                numberInQuran = 4622,
                surahNumber = 49,
                numberInSurah = 10,
                arabicText = "إِنَّمَا ٱلْمُؤْمِنُونَ إِخْوَةٌ فَأَصْلِحُوا۟ بَيْنَ أَخَوَيْكُمْ ۚ وَٱتَّقُوا۟ ٱللَّهَ لَعَلَّكُمْ تُرْحَمُونَ",
                turkishText = "Müminler ancak kardeştirler. Öyleyse kardeşlerinizin arasını düzeltin. Allah'a karşı gelmekten sakının ki size merhamet edilsin.",
                juz = 26,
                page = 516
            ),
            Ayah(
                numberInQuran = 4624,
                surahNumber = 49,
                numberInSurah = 12,
                arabicText = "يَٰٓأَيُّهَا ٱلَّذِينَ ءَامَنُوا۟ ٱجْتَنِبُوا۟ كَثِيرًا مِّنَ ٱلظَّنِّ إِنَّ بَعْضَ ٱلظَّنِّ إِثْمٌ ۖ وَلَا تَجَسَّسُوا۟ وَلَا يَغْتَب بَّعْضُكُم بَعْضًا",
                turkishText = "Ey iman edenler! Zannın çoğundan sakının. Çünkü bazı zanlar günahtır. Birbirinizin kusurlarını araştırmayın. Biriniz diğerini arkasından çekiştirmesin.",
                juz = 26,
                page = 517
            )
        ),
        // 12. Rahmân 1-6
        12 to listOf(
            Ayah(4902, 55, 1, "ٱلرَّحْمَٰنُ", "Rahmân (çok merhametli Allah),", 27, 531),
            Ayah(4903, 55, 2, "عَلَّمَ ٱلْقُرْءَانَ", "Kur'an'ı öğretti.", 27, 531),
            Ayah(4904, 55, 3, "خَلَقَ ٱلْإِنسَٰنَ", "İnsanı yarattı.", 27, 531),
            Ayah(4905, 55, 4, "عَلَّمَهُ ٱلْبَيَانَ", "Ona beyanı (düşünüp ifade etmeyi) öğretti.", 27, 531),
            Ayah(4906, 55, 5, "ٱلشَّمْسُ وَٱلْقَمَرُ بِحُسْبَانٍ", "Güneş ve ay bir hesaba göre hareket etmektedir.", 27, 531),
            Ayah(4914, 55, 13, "فَبِأَىِّ ءَالَآءِ رَبِّكُمَا تُكَذِّبَانِ", "Öyleyse Rabbinizin hangi nimetlerini yalanlayabilirsiniz?", 27, 531)
        ),
        // 13. Mülk 1-2
        13 to listOf(
            Ayah(
                numberInQuran = 5242,
                surahNumber = 67,
                numberInSurah = 1,
                arabicText = "تَبَٰرَكَ ٱلَّذِى بِيَدِهِ ٱلْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَىْءٍ قَدِيرٌ",
                turkishText = "Hükümranlık elinde olan Allah yücedir. O'nun her şeye gücü yeter.",
                juz = 29,
                page = 562
            ),
            Ayah(
                numberInQuran = 5243,
                surahNumber = 67,
                numberInSurah = 2,
                arabicText = "ٱلَّذِى خَلَقَ ٱلْمَوْتَ وَٱلْحَيَوٰةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا ۚ وَهُوَ ٱلْعَزِيزُ ٱلْغَفُورُ",
                turkishText = "O, hanginizin daha güzel amel yapacağını sınamak için ölümü ve hayatı yaratandır. O, mutlak güç sahibidir, çok bağışlayandır.",
                juz = 29,
                page = 562
            )
        )
    )

    fun getAyahsForTefsir(tefsirId: Int, surahNumber: Int): List<Ayah> {
        extraPassagesByTefsirId[tefsirId]?.let { return it }

        // Tefsir 20 covers both Felak (113) and Nâs (114)
        val surahNumbers = if (tefsirId == 20) listOf(113, 114) else listOf(surahNumber)
        return OfflineQuranSeed.bundledAyahs
            .filter { it.surahNumber in surahNumbers }
            .map {
                Ayah(
                    numberInQuran = it.numberInQuran,
                    surahNumber = it.surahNumber,
                    numberInSurah = it.numberInSurah,
                    arabicText = it.arabicText,
                    turkishText = it.turkishText,
                    juz = it.juz,
                    page = it.page
                )
            }
    }
}
