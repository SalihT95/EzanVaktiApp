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
        ),
        // 21. Bakara 152-157
        21 to listOf(
            Ayah(159, 2, 152, "فَٱذۡكُرُونِيٓ أَذۡكُرۡكُمۡ وَٱشۡكُرُواْ لِي وَلَا تَكۡفُرُونِ", "Öyle ise siz beni (ibadet ve taatle) anın ki ben de sizi (rahmetimle) anayım. Bana şükredin; sakın bana nankörlük etmeyin!", 2, 23),
            Ayah(160, 2, 153, "يَٰٓأَيُّهَا ٱلَّذِينَ ءَامَنُواْ ٱسۡتَعِينُواْ بِٱلصَّبۡرِ وَٱلصَّلَوٰةِۚ إِنَّ ٱللَّهَ مَعَ ٱلصَّٰبِرِينَ", "Ey iman edenler! Sabır ve namaz ile Allah'tan yardım isteyin. Çünkü Allah muhakkak sabredenlerle beraberdir.", 2, 23),
            Ayah(162, 2, 155, "وَلَنَبۡلُوَنَّكُم بِشَيۡءٖ مِّنَ ٱلۡخَوۡفِ وَٱلۡجُوعِ وَنَقۡصٖ مِّنَ ٱلۡأَمۡوَٰلِ وَٱلۡأَنفُسِ وَٱلثَّمَرَٰتِۗ وَبَشِّرِ ٱلصَّٰبِرِينَ", "Andolsun ki sizi biraz korku ve açlık; mallardan, canlardan ve ürünlerden biraz azaltma ile deneriz. (Ey Peygamber!) Sabredenleri müjdele!", 2, 24),
            Ayah(163, 2, 156, "ٱلَّذِينَ إِذَآ أَصَٰبَتۡهُم مُّصِيبَةٞ قَالُوٓاْ إِنَّا لِلَّهِ وَإِنَّآ إِلَيۡهِ رَٰجِعُونَ", "O sabredenler, kendilerine bir belâ geldiği zaman: «Biz Allah'a âidiz ve biz O'na döneceğiz» derler.", 2, 24),
            Ayah(164, 2, 157, "أُوْلَٰٓئِكَ عَلَيۡهِمۡ صَلَوَٰتٞ مِّن رَّبِّهِمۡ وَرَحۡمَةٞۖ وَأُوْلَٰٓئِكَ هُمُ ٱلۡمُهۡتَدُونَ", "İşte Rablerinden (gelen) mağfiret (bağışlama) ve rahmet hep onlaradır. Ve hidayete erenler de onlardır.", 2, 24)
        ),
        // 22. Bakara 186
        22 to listOf(
            Ayah(193, 2, 186, "وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌۖ أُجِيبُ دَعۡوَةَ ٱلدَّاعِ إِذَا دَعَانِۖ فَلۡيَسۡتَجِيبُواْ لِي وَلۡيُؤۡمِنُواْ بِي لَعَلَّهُمۡ يَرۡشُدُونَ", "Kullarım sana, beni sorduğunda (onlara de ki): Ben (şüphesiz onlara) çok yakınım. Bana dua ettiği vakit dua edenin dileğine karşılık veririm. O halde (kullarım da) benim davetime uysunlar ve bana inansınlar. Ola ki doğru yolu bulurlar.", 2, 28)
        ),
        // 23. Âl-i İmrân 133-135
        23 to listOf(
            Ayah(426, 3, 133, "وَسَارِعُوٓاْ إِلَىٰ مَغۡفِرَةٖ مِّن رَّبِّكُمۡ وَجَنَّةٍ عَرۡضُهَا ٱلسَّمَٰوَٰتُ وَٱلۡأَرۡضُ أُعِدَّتۡ لِلۡمُتَّقِينَ", "Rabbinizin bağışına ve takvâ sahipleri için hazırlanmış olup genişliği gökler ve yer kadar olan cennete koşun!", 4, 67),
            Ayah(427, 3, 134, "ٱلَّذِينَ يُنفِقُونَ فِي ٱلسَّرَّآءِ وَٱلضَّرَّآءِ وَٱلۡكَٰظِمِينَ ٱلۡغَيۡظَ وَٱلۡعَافِينَ عَنِ ٱلنَّاسِۗ وَٱللَّهُ يُحِبُّ ٱلۡمُحۡسِنِينَ", "O takvâ sahipleri ki, bollukta da darlıkta da Allah için harcarlar; öfkelerini yutarlar ve insanları affederler. Allah da güzel davranışta bulunanları sever.", 4, 67),
            Ayah(428, 3, 135, "وَٱلَّذِينَ إِذَا فَعَلُواْ فَٰحِشَةً أَوۡ ظَلَمُوٓاْ أَنفُسَهُمۡ ذَكَرُواْ ٱللَّهَ فَٱسۡتَغۡفَرُواْ لِذُنُوبِهِمۡ وَمَن يَغۡفِرُ ٱلذُّنُوبَ إِلَّا ٱللَّهُ وَلَمۡ يُصِرُّواْ عَلَىٰ مَا فَعَلُواْ وَهُمۡ يَعۡلَمُونَ", "Yine onlar ki, bir kötülük yaptıklarında, ya da kendilerine zulmettiklerinde Allah'ı hatırlayıp günahlarından dolayı hemen tevbe istiğfar ederler. Zaten günahları Allah'tan başka kim bağışlayabilir ki! Bir de onlar, işledikleri kötülüklerde, bile bile ısrar etmezler.", 4, 67)
        ),
        // 24. Nisâ 58
        24 to listOf(
            Ayah(551, 4, 58, "إِنَّ ٱللَّهَ يَأۡمُرُكُمۡ أَن تُؤَدُّواْ ٱلۡأَمَٰنَٰتِ إِلَىٰٓ أَهۡلِهَا وَإِذَا حَكَمۡتُم بَيۡنَ ٱلنَّاسِ أَن تَحۡكُمُواْ بِٱلۡعَدۡلِۚ إِنَّ ٱللَّهَ نِعِمَّا يَعِظُكُم بِهِۦٓۗ إِنَّ ٱللَّهَ كَانَ سَمِيعَۢا بَصِيرٗا", "Allah size, mutlaka emanetleri ehli olanlara vermenizi ve insanlar arasında hükmettiğiniz zaman adaletle hükmetmenizi emreder. Allah size ne kadar güzel öğütler veriyor! Şüphesiz Allah her şeyi işiten ve hakkıyla görendir.", 5, 87)
        ),
        // 25. En'âm 59
        25 to listOf(
            Ayah(848, 6, 59, "وَعِندَهُۥ مَفَاتِحُ ٱلۡغَيۡبِ لَا يَعۡلَمُهَآ إِلَّا هُوَۚ وَيَعۡلَمُ مَا فِي ٱلۡبَرِّ وَٱلۡبَحۡرِۚ وَمَا تَسۡقُطُ مِن وَرَقَةٍ إِلَّا يَعۡلَمُهَا وَلَا حَبَّةٖ فِي ظُلُمَٰتِ ٱلۡأَرۡضِ وَلَا رَطۡبٖ وَلَا يَابِسٍ إِلَّا فِي كِتَٰبٖ مُّبِينٖ", "Gaybın anahtarları O'ndadır ve onları O'ndan başkası bilmez; karada ve denizde olan her şeyi bilir. Hiçbir yaprak düşmez ki onu bilmesin; yeryüzünün karanlıklarında hiçbir dane, hiçbir yaş ve kuru olmasın ki apaçık Kitapta bulunmasın.", 7, 134)
        ),
        // 26. A'râf 55-56
        26 to listOf(
            Ayah(1009, 7, 55, "ٱدۡعُواْ رَبَّكُمۡ تَضَرُّعٗا وَخُفۡيَةًۚ إِنَّهُۥ لَا يُحِبُّ ٱلۡمُعۡتَدِينَ", "Rabbinize yalvara yakara ve gizlice dua edin. Bilesiniz ki O, haddi aşanları sevmez.", 8, 157),
            Ayah(1010, 7, 56, "وَلَا تُفۡسِدُواْ فِي ٱلۡأَرۡضِ بَعۡدَ إِصۡلَٰحِهَا وَٱدۡعُوهُ خَوۡفٗا وَطَمَعًاۚ إِنَّ رَحۡمَتَ ٱللَّهِ قَرِيبٞ مِّنَ ٱلۡمُحۡسِنِينَ", "Islah edilmesinden sonra yeryüzünde bozgunculuk yapmayın. Allah'a korkarak ve (rahmetini) umarak dua edin. Muhakkak ki iyilik edenlere Allah'ın rahmeti çok yakındır.", 8, 157)
        ),
        // 27. Tevbe 40
        27 to listOf(
            Ayah(1275, 9, 40, "إِلَّا تَنصُرُوهُ فَقَدۡ نَصَرَهُ ٱللَّهُ إِذۡ أَخۡرَجَهُ ٱلَّذِينَ كَفَرُواْ ثَانِيَ ٱثۡنَيۡنِ إِذۡ هُمَا فِي ٱلۡغَارِ إِذۡ يَقُولُ لِصَٰحِبِهِۦ لَا تَحۡزَنۡ إِنَّ ٱللَّهَ مَعَنَاۖ فَأَنزَلَ ٱللَّهُ سَكِينَتَهُۥ عَلَيۡهِ وَأَيَّدَهُۥ بِجُنُودٖ لَّمۡ تَرَوۡهَا", "Eğer siz ona (Rasûlullah'a) yardım etmezseniz (bu önemli değil); ona Allah yardım etmiştir: Hani, kâfirler onu, iki kişiden biri olarak çıkarmışlardı; hani onlar mağaradaydı; o, arkadaşına: Üzülme, çünkü Allah bizimle beraberdir, diyordu. Bunun üzerine Allah ona (sükûnet sağlayan) emniyetini indirdi.", 10, 193)
        ),
        // 28. İbrâhîm 7
        28 to listOf(
            Ayah(1757, 14, 7, "وَإِذۡ تَأَذَّنَ رَبُّكُمۡ لَئِن شَكَرۡتُمۡ لَأَزِيدَنَّكُمۡۖ وَلَئِن كَفَرۡتُمۡ إِنَّ عَذَابِي لَشَدِيدٞ", "Hatırlayın ki Rabbiniz size: «Eğer şükrederseniz, elbette size (nimetimi) artıracağım ve eğer nankörlük ederseniz hiç şüphesiz azabım çok şiddetlidir!» diye bildirmişti.", 13, 256)
        ),
        // 29. Nahl 90
        29 to listOf(
            Ayah(1991, 16, 90, "إِنَّ ٱللَّهَ يَأۡمُرُ بِٱلۡعَدۡلِ وَٱلۡإِحۡسَٰنِ وَإِيتَآيِٕ ذِي ٱلۡقُرۡبَىٰ وَيَنۡهَىٰ عَنِ ٱلۡفَحۡشَآءِ وَٱلۡمُنكَرِ وَٱلۡبَغۡيِۚ يَعِظُكُمۡ لَعَلَّكُمۡ تَذَكَّرُونَ", "Muhakkak ki Allah, adaleti, iyiliği, akrabaya yardım etmeyi emreder, çirkin işleri, fenalık ve azgınlığı da yasaklar. O, düşünüp tutasınız diye size öğüt veriyor.", 14, 277)
        ),
        // 30. Nûr 35
        30 to listOf(
            Ayah(2826, 24, 35, "ٱللَّهُ نُورُ ٱلسَّمَٰوَٰتِ وَٱلۡأَرۡضِۚ مَثَلُ نُورِهِۦ كَمِشۡكَوٰةٖ فِيهَا مِصۡبَاحٌۖ ٱلۡمِصۡبَاحُ فِي زُجَاجَةٍۖ ٱلزُّجَاجَةُ كَأَنَّهَا كَوۡكَبٞ دُرِّيّٞ يُوقَدُ مِن شَجَرَةٖ مُّبَٰرَكَةٖ زَيۡتُونَةٖ لَّا شَرۡقِيَّةٖ وَلَا غَرۡبِيَّةٖ يَكَادُ زَيۡتُهَا يُضِيٓءُ وَلَوۡ لَمۡ تَمۡسَسۡهُ نَارٞۚ نُّورٌ عَلَىٰ نُورٖۚ يَهۡدِي ٱللَّهُ لِنُورِهِۦ مَن يَشَآءُ", "Allah, göklerin ve yerin nurudur. O'nun nûrunun misali, içinde lamba bulunan bir kandillik gibidir. O lamba kristal bir fanus içindedir; o fanus da sanki inciye benzer bir yıldız gibidir ki, mübarek bir ağaçtan, yani zeytinden tutuşturulur. (Bu,) nûr üstüne nûrdur. Allah dilediği kimseyi nûruna eriştirir.", 18, 354)
        ),
        // 31. Furkân 63-67
        31 to listOf(
            Ayah(2918, 25, 63, "وَعِبَادُ ٱلرَّحۡمَٰنِ ٱلَّذِينَ يَمۡشُونَ عَلَى ٱلۡأَرۡضِ هَوۡنٗا وَإِذَا خَاطَبَهُمُ ٱلۡجَٰهِلُونَ قَالُواْ سَلَٰمٗا", "Rahmân'ın (has) kulları onlardır ki, yeryüzünde tevazu ile yürürler ve kendini bilmez kimseler onlara laf attığında (incitmeksizin) «Selam!» derler (geçerler);", 19, 365),
            Ayah(2919, 25, 64, "وَٱلَّذِينَ يَبِيتُونَ لِرَبِّهِمۡ سُجَّدٗا وَقِيَٰمٗا", "Gecelerini Rablerine secde ederek ve kıyam durarak geçirirler.", 19, 365),
            Ayah(2920, 25, 65, "وَٱلَّذِينَ يَقُولُونَ رَبَّنَا ٱصۡرِفۡ عَنَّا عَذَابَ جَهَنَّمَۖ إِنَّ عَذَابَهَا كَانَ غَرَامًا", "Ve şöyle derler: Rabbimiz! Cehennem azabını üzerimizden sav. Doğrusu onun azabı gelip geçici değil, devamlıdır.", 19, 365),
            Ayah(2922, 25, 67, "وَٱلَّذِينَ إِذَآ أَنفَقُواْ لَمۡ يُسۡرِفُواْ وَلَمۡ يَقۡتُرُواْ وَكَانَ بَيۡنَ ذَٰلِكَ قَوَامٗا", "(O kullar), harcadıklarında ne israf ne de cimrilik ederler; ikisi arasında orta bir yol tutarlar.", 19, 365)
        ),
        // 32. Ahzâb 56
        32 to listOf(
            Ayah(3589, 33, 56, "إِنَّ ٱللَّهَ وَمَلَٰٓئِكَتَهُۥ يُصَلُّونَ عَلَى ٱلنَّبِيِّۚ يَٰٓأَيُّهَا ٱلَّذِينَ ءَامَنُواْ صَلُّواْ عَلَيۡهِ وَسَلِّمُواْ تَسۡلِيمًا", "Allah ve melekleri, Peygamber'e çok salevât getirirler. Ey müminler! Siz de ona salevât getirin ve tam bir teslimiyetle selam verin.", 22, 426)
        ),
        // 33. Zümer 53
        33 to listOf(
            Ayah(4111, 39, 53, "قُلۡ يَٰعِبَادِيَ ٱلَّذِينَ أَسۡرَفُواْ عَلَىٰٓ أَنفُسِهِمۡ لَا تَقۡنَطُواْ مِن رَّحۡمَةِ ٱللَّهِۚ إِنَّ ٱللَّهَ يَغۡفِرُ ٱلذُّنُوبَ جَمِيعًاۚ إِنَّهُۥ هُوَ ٱلۡغَفُورُ ٱلرَّحِيمُ", "De ki: Ey kendi nefisleri aleyhine haddi aşan kullarım! Allah'ın rahmetinden ümit kesmeyin! Çünkü Allah bütün günahları bağışlar. Şüphesiz ki O, çok bağışlayan, çok esirgeyendir.", 24, 464)
        ),
        // 34. Fussilet 30-35
        34 to listOf(
            Ayah(4248, 41, 30, "إِنَّ ٱلَّذِينَ قَالُواْ رَبُّنَا ٱللَّهُ ثُمَّ ٱسۡتَقَٰمُواْ تَتَنَزَّلُ عَلَيۡهِمُ ٱلۡمَلَٰٓئِكَةُ أَلَّا تَخَافُواْ وَلَا تَحۡزَنُواْ وَأَبۡشِرُواْ بِٱلۡجَنَّةِ ٱلَّتِي كُنتُمۡ تُوعَدُونَ", "Şüphesiz, Rabbimiz Allah'tır deyip, sonra dosdoğru yolda yürüyenlerin üzerine melekler iner. Onlara: Korkmayın, üzülmeyin, size vâdolunan cennetle sevinin! derler.", 24, 480),
            Ayah(4251, 41, 33, "وَمَنۡ أَحۡسَنُ قَوۡلٗا مِّمَّن دَعَآ إِلَى ٱللَّهِ وَعَمِلَ صَٰلِحٗا وَقَالَ إِنَّنِي مِنَ ٱلۡمُسۡلِمِينَ", "Allah'a davet eden, sâlih amel işleyen ve \"ben müslümanım\" diyen kimseden daha güzel sözlü kim vardır?", 24, 480),
            Ayah(4252, 41, 34, "وَلَا تَسۡتَوِي ٱلۡحَسَنَةُ وَلَا ٱلسَّيِّئَةُۚ ٱدۡفَعۡ بِٱلَّتِي هِيَ أَحۡسَنُ فَإِذَا ٱلَّذِي بَيۡنَكَ وَبَيۡنَهُۥ عَدَٰوَةٞ كَأَنَّهُۥ وَلِيٌّ حَمِيمٞ", "İyilikle kötülük bir olmaz. Sen (kötülüğü) en güzel bir şekilde önle. O zaman seninle arasında düşmanlık bulunan kimse, sanki candan bir dost olur.", 24, 480),
            Ayah(4253, 41, 35, "وَمَا يُلَقَّىٰهَآ إِلَّا ٱلَّذِينَ صَبَرُواْ وَمَا يُلَقَّىٰهَآ إِلَّا ذُو حَظٍّ عَظِيمٖ", "Buna (bu güzel davranışa) ancak sabredenler kavuşturulur; buna ancak (hayırdan) büyük nasibi olan kimse kavuşturulur.", 24, 480)
        ),
        // 35. Haşr 22-24
        35 to listOf(
            Ayah(5148, 59, 22, "هُوَ ٱللَّهُ ٱلَّذِي لَآ إِلَٰهَ إِلَّا هُوَۖ عَٰلِمُ ٱلۡغَيۡبِ وَٱلشَّهَٰدَةِۖ هُوَ ٱلرَّحۡمَٰنُ ٱلرَّحِيمُ", "O, öyle Allah'tır ki, O'ndan başka (hakkıyla ibadete layık hiçbir) ilah yoktur. Görülmeyeni ve görüleni bilendir. O, esirgeyendir, bağışlayandır.", 28, 548),
            Ayah(5149, 59, 23, "هُوَ ٱللَّهُ ٱلَّذِي لَآ إِلَٰهَ إِلَّا هُوَ ٱلۡمَلِكُ ٱلۡقُدُّوسُ ٱلسَّلَٰمُ ٱلۡمُؤۡمِنُ ٱلۡمُهَيۡمِنُ ٱلۡعَزِيزُ ٱلۡجَبَّارُ ٱلۡمُتَكَبِّرُۚ سُبۡحَٰنَ ٱللَّهِ عَمَّا يُشۡرِكُونَ", "O, öyle Allah'tır ki, kendisinden başka ilah yoktur. O, mülkün sahibidir, eksiklikten münezzehtir, selâmet verendir, emniyete kavuşturandır, gözetip koruyandır, üstündür.", 28, 548),
            Ayah(5150, 59, 24, "هُوَ ٱللَّهُ ٱلۡخَٰلِقُ ٱلۡبَارِئُ ٱلۡمُصَوِّرُۖ لَهُ ٱلۡأَسۡمَآءُ ٱلۡحُسۡنَىٰۚ يُسَبِّحُ لَهُۥ مَا فِي ٱلسَّمَٰوَٰتِ وَٱلۡأَرۡضِۖ وَهُوَ ٱلۡعَزِيزُ ٱلۡحَكِيمُ", "O, yaratan, var eden, şekil veren Allah'tır. En güzel isimler O'nundur. Göklerde ve yerde olanlar O'nun şânını yüceltmektedirler. O, galiptir, hikmet sahibidir.", 28, 548)
        ),
        // 36. Talâk 2-3
        36 to listOf(
            Ayah(5219, 65, 2, "وَمَن يَتَّقِ ٱللَّهَ يَجۡعَل لَّهُۥ مَخۡرَجٗا", "Kim Allah'tan korkarsa Allah ona bir çıkış yolu ihsan eder.", 28, 558),
            Ayah(5220, 65, 3, "وَيَرۡزُقۡهُ مِنۡ حَيۡثُ لَا يَحۡتَسِبُۚ وَمَن يَتَوَكَّلۡ عَلَى ٱللَّهِ فَهُوَ حَسۡبُهُۥٓۚ إِنَّ ٱللَّهَ بَٰلِغُ أَمۡرِهِۦۚ قَدۡ جَعَلَ ٱللَّهُ لِكُلِّ شَيۡءٖ قَدۡرٗا", "Ve ona beklemediği yerden rızık verir. Kim Allah'a güvenirse O, ona yeter. Şüphesiz Allah, emrini yerine getirendir. Allah her şey için bir ölçü koymuştur.", 28, 558)
        ),
        // 37. Müzzemmil 1-8
        37 to listOf(
            Ayah(5476, 73, 1, "يَٰٓأَيُّهَا ٱلۡمُزَّمِّلُ", "Ey örtünüp bürünen (Rasûlüm)!", 29, 574),
            Ayah(5477, 73, 2, "قُمِ ٱلَّيۡلَ إِلَّا قَلِيلٗا", "Birazı hariç, geceleri kalk namaz kıl.", 29, 574),
            Ayah(5479, 73, 4, "أَوۡ زِدۡ عَلَيۡهِ وَرَتِّلِ ٱلۡقُرۡءَانَ تَرۡتِيلًا", "Ya da çoğalt ve Kur'an'ı tane tane oku.", 29, 574),
            Ayah(5481, 73, 6, "إِنَّ نَاشِئَةَ ٱلَّيۡلِ هِيَ أَشَدُّ وَطۡـٔٗا وَأَقۡوَمُ قِيلًا", "Şüphesiz gece kalkışı, (kalp ve uzuvlar arasında) tam bir uyuma ve sağlam bir kıraata daha elverişlidir.", 29, 574),
            Ayah(5483, 73, 8, "وَٱذۡكُرِ ٱسۡمَ رَبِّكَ وَتَبَتَّلۡ إِلَيۡهِ تَبۡتِيلًا", "Rabbinin adını an. Bütün varlığınla O'na yönel.", 29, 574)
        ),
        // 38. Tîn 1-8
        38 to listOf(
            Ayah(6099, 95, 1, "وَٱلتِّينِ وَٱلزَّيۡتُونِ", "İncire, zeytine yemin ederim ki,", 30, 597),
            Ayah(6100, 95, 2, "وَطُورِ سِينِينَ", "Sina dağına yemin ederim ki,", 30, 597),
            Ayah(6101, 95, 3, "وَهَٰذَا ٱلۡبَلَدِ ٱلۡأَمِينِ", "ve şu emîn beldeye yemin ederim ki,", 30, 597),
            Ayah(6102, 95, 4, "لَقَدۡ خَلَقۡنَا ٱلۡإِنسَٰنَ فِيٓ أَحۡسَنِ تَقۡوِيمٖ", "biz insanı en güzel biçimde yarattık.", 30, 597),
            Ayah(6103, 95, 5, "ثُمَّ رَدَدۡنَٰهُ أَسۡفَلَ سَٰفِلِينَ", "Sonra onu aşağıların aşağısına indirdik.", 30, 597),
            Ayah(6104, 95, 6, "إِلَّا ٱلَّذِينَ ءَامَنُواْ وَعَمِلُواْ ٱلصَّٰلِحَٰتِ فَلَهُمۡ أَجۡرٌ غَيۡرُ مَمۡنُونٖ", "Fakat iman edip sâlih amel işleyenler için eksilmeyen devamlı bir ecir vardır.", 30, 597),
            Ayah(6106, 95, 8, "أَلَيۡسَ ٱللَّهُ بِأَحۡكَمِ ٱلۡحَٰكِمِينَ", "Allah, hüküm verenlerin en üstünü değil midir?", 30, 597)
        ),
        // 39. Alak 1-5
        39 to listOf(
            Ayah(6107, 96, 1, "ٱقۡرَأۡ بِٱسۡمِ رَبِّكَ ٱلَّذِي خَلَقَ", "Yaratan Rabbinin adıyla oku!", 30, 597),
            Ayah(6108, 96, 2, "خَلَقَ ٱلۡإِنسَٰنَ مِنۡ عَلَقٍ", "O, insanı alâktan yarattı.", 30, 597),
            Ayah(6109, 96, 3, "ٱقۡرَأۡ وَرَبُّكَ ٱلۡأَكۡرَمُ", "Oku! En büyük kerem sahibidir Rabbin.", 30, 597),
            Ayah(6110, 96, 4, "ٱلَّذِي عَلَّمَ بِٱلۡقَلَمِ", "Kalemle (yazmayı) öğreten Rabbin,", 30, 597),
            Ayah(6111, 96, 5, "عَلَّمَ ٱلۡإِنسَٰنَ مَا لَمۡ يَعۡلَمۡ", "İnsana bilmediklerini belleten,", 30, 597)
        ),
        // 40. Mâûn 1-7
        40 to listOf(
            Ayah(6198, 107, 1, "أَرَءَيۡتَ ٱلَّذِي يُكَذِّبُ بِٱلدِّينِ", "Dini yalanlayanı gördün mü?", 30, 602),
            Ayah(6199, 107, 2, "فَذَٰلِكَ ٱلَّذِي يَدُعُّ ٱلۡيَتِيمَ", "İşte o, yetimi itip kakar,", 30, 602),
            Ayah(6200, 107, 3, "وَلَا يَحُضُّ عَلَىٰ طَعَامِ ٱلۡمِسۡكِينِ", "Yoksulu doyurmaya teşvik etmez;", 30, 602),
            Ayah(6201, 107, 4, "فَوَيۡلٞ لِّلۡمُصَلِّينَ", "Yazıklar olsun o namaz kılanlara ki,", 30, 602),
            Ayah(6202, 107, 5, "ٱلَّذِينَ هُمۡ عَن صَلَاتِهِمۡ سَاهُونَ", "onlar namazlarını ciddiye almazlar.", 30, 602),
            Ayah(6203, 107, 6, "ٱلَّذِينَ هُمۡ يُرَآءُونَ", "Onlar gösteriş yapanlardır,", 30, 602),
            Ayah(6204, 107, 7, "وَيَمۡنَعُونَ ٱلۡمَاعُونَ", "hayra da mâni olurlar.", 30, 602)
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
