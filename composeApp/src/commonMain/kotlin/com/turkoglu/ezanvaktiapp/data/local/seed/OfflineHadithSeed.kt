package com.turkoglu.ezanvaktiapp.data.local.seed

import com.turkoglu.ezanvaktiapp.data.local.entity.HadithEntity

object OfflineHadithSeed {

    val categories: List<String> = listOf(
        "Tümü",
        "İman",
        "Namaz",
        "Ahlak",
        "Dua ve Zikir",
        "Sabır ve Şükür",
        "İlim",
        "Aile ve Kardeşlik",
        "Oruç ve İbadet"
    )

    val hadiths: List<HadithEntity> = listOf(
        HadithEntity(
            id = 1,
            category = "İman",
            title = "Ameller Niyetlere Göredir",
            arabicText = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            turkishText = "Ameller ancak niyetlere göredir. Herkesin niyet ettiği ne ise eline geçecek olan ancak odur.",
            narrator = "Hz. Ömer (r.a.)",
            source = "Buhârî, Bed'ü'l-vahy, 1; Müslim, İmâre, 155",
            explanation = "İbadetlere ve günlük davranışlara değer kazandıran temel unsur kalpteki ihlas ve samimi niyettir."
        ),
        HadithEntity(
            id = 2,
            category = "Namaz",
            title = "Namaz Dinin Direğidir",
            arabicText = "رَأْسُ الأَمْرِ الإِسْلاَمُ، وَعَمُودُهُ الصَّلاَةُ",
            turkishText = "Her işin başı İslam, direği ise namazdır.",
            narrator = "Hz. Muâz b. Cebel (r.a.)",
            source = "Tirmizî, İmân, 8; İbn Mâce, Fiten, 12",
            explanation = "Nasıl ki direksiz bir çadır ayakta duramazsa, namazsız bir dindarlık da gücünü ve bütünlüğünü kaybeder."
        ),
        HadithEntity(
            id = 3,
            category = "Namaz",
            title = "Beş Vakit Namazın Günahları Temizlemesi",
            arabicText = "أَرَأَيْتُمْ لَوْ أَنَّ نَهَرًا بِبَابِ أَحَدِكُمْ يَغْتَسِلُ فِيهِ كُلَّ يَوْمٍ خَمْسًا، مَا تَقُولُ ذَلِكَ يُبْقِي مِنْ دَرَنِهِ",
            turkishText = "Birinizin kapısının önünden bir nehir aksa ve o kimse her gün bu nehirde beş defa yıkansa, üzerinde hiç kir kalır mı? İşte beş vakit namaz da böyledir; Allah onunla günahları siler.",
            narrator = "Hz. Ebû Hüreyre (r.a.)",
            source = "Buhârî, Mevâkît, 6; Müslim, Mesâcid, 283",
            explanation = "Beş vakit namaz, kulun ruhunu günün yorgunluk ve kusurlarından arındıran manevî bir yenilenmedir."
        ),
        HadithEntity(
            id = 4,
            category = "Namaz",
            title = "Allah'a En Sevimli Amel: Vaktinde Kılınan Namaz",
            arabicText = "أَيُّ العَمَلِ أَحَبُّ إِلَى اللَّهِ؟ قَالَ: الصَّلاَةُ عَلَى وَقْتِهَا",
            turkishText = "Allah'a en sevimli amel hangisidir? diye soruldu. Peygamberimiz: 'Vaktinde kılınan namazdır' buyurdu. Sonra hangisidir? denildi. 'Anne-babaya iyilik etmektir' buyurdu.",
            narrator = "Hz. Abdullah b. Mes'ûd (r.a.)",
            source = "Buhârî, Mevâkît, 5; Müslim, İmân, 137",
            explanation = "Namazı vaktinde ve özenle kılmak, kulun Rabbine verdiği değeri ve disiplinini gösterir."
        ),
        HadithEntity(
            id = 5,
            category = "Ahlak",
            title = "Güzel Ahlakı Tamamlamak",
            arabicText = "إِنَّمَا بُعِثْتُ لِأُتَمِّمَ صَالِحَ الأَخْلاَقِ",
            turkishText = "Ben ancak güzel ahlakı tamamlamak için gönderildim.",
            narrator = "Hz. Ebû Hüreyre (r.a.)",
            source = "Muvatta', Hüsnü'l-hulk, 8; Ahmed b. Hanbel, II, 381",
            explanation = "İslam'ın bütün ibadet ve ilkeleri nihayetinde dürüst, merhametli ve erdemli bir insan inşa etmeyi hedefler."
        ),
        HadithEntity(
            id = 6,
            category = "Ahlak",
            title = "Tebessüm Sadakadır",
            arabicText = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            turkishText = "Kardeşinin yüzüne tebessüm etmen senin için bir sadakadır.",
            narrator = "Hz. Ebû Zer (r.a.)",
            source = "Tirmizî, Birr, 36",
            explanation = "İyilik yalnızca maddî imkânlarla sınırlı değildir; güler yüz, güzel söz ve gönül almak da ibadet değerindedir."
        ),
        HadithEntity(
            id = 7,
            category = "Ahlak",
            title = "Kolaylaştırınız, Zorlaştırmayınız",
            arabicText = "يَسِّرُوا وَلاَ تُعَسِّرُوا، وَبَشِّرُوا وَلاَ تُنَفِّرُوا",
            turkishText = "Kolaylaştırınız, zorlaştırmayınız; müjdeleyiniz, nefret ettirmeyiniz.",
            narrator = "Hz. Enes b. Mâlik (r.a.)",
            source = "Buhârî, İlim, 11; Müslim, Cihâd, 8",
            explanation = "Din davetinde ve insan ilişkilerinde üslubun merhametli, yapıcı ve ümit verici olması esastır."
        ),
        HadithEntity(
            id = 8,
            category = "Ahlak",
            title = "İnsanların En Hayırlısı",
            arabicText = "خَيْرُ النَّاسِ أَنْفَعُهُمْ لِلنَّاسِ",
            turkishText = "İnsanların en hayırlısı, insanlara en faydalı olanıdır.",
            narrator = "Hz. Câbir (r.a.)",
            source = "Taberânî, el-Mu'cemü'l-evsat, VI, 58; Süyûtî, el-Câmiu's-sağîr",
            explanation = "Mümin sadece kendisi için yaşamaz; çevresine, ailesine ve topluma iyilik ve fayda üretir."
        ),
        HadithEntity(
            id = 9,
            category = "Dua ve Zikir",
            title = "Dua İbadetin Özüdür",
            arabicText = "الدُّعَاءُ هُوَ الْعِبَادَةُ",
            turkishText = "Dua, ibadetin ta kendisidir.",
            narrator = "Hz. Nu'mân b. Beşîr (r.a.)",
            source = "Ebû Dâvûd, Vitr, 23; Tirmizî, Tefsîr, 40",
            explanation = "Dua, kulun acziyetini bilerek yalnızca Allah'a yönelmesinin ve O'na güvenmesinin en saf halidir."
        ),
        HadithEntity(
            id = 10,
            category = "Dua ve Zikir",
            title = "Dile Hafif, Mizanda Ağır İki Söz",
            arabicText = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي المِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ العَظِيمِ",
            turkishText = "Dile hafif, mizanda ağır, Rahmân'a sevgili olan iki söz vardır: 'Sübhânallâhi ve bi-hamdihî, Sübhânallâhi'l-azîm.'",
            narrator = "Hz. Ebû Hüreyre (r.a.)",
            source = "Buhârî, Deavât, 65; Müslim, Zikir, 31",
            explanation = "Gün içinde dilin Allah'ı tesbih ve hamd ile meşgul olması kalbi diri tutar ve büyük ecir kazandırır."
        ),
        HadithEntity(
            id = 11,
            category = "Dua ve Zikir",
            title = "Rabbini Anan ile Anmayan",
            arabicText = "مَثَلُ الَّذِي يَذْكُرُ رَبَّهُ وَالَّذِي لاَ يَذْكُرُ رَبَّهُ، مَثَلُ الحَيِّ وَالمَيِّتِ",
            turkishText = "Rabbini zikreden kimse ile zikretmeyen kimsenin misali, diri ile ölünün misali gibidir.",
            narrator = "Hz. Ebû Mûsâ el-Eş'arî (r.a.)",
            source = "Buhârî, Deavât, 66; Müslim, Müsâfirîn, 211",
            explanation = "Kalbin manevî diriliği, Allah'ı anmak ve O'nun huzurunda olduğunun bilinciyle yaşamakla mümkündür."
        ),
        HadithEntity(
            id = 12,
            category = "Sabır ve Şükür",
            title = "Müminin Her Hali Hayırdır",
            arabicText = "عَجَبًا لِأَمْرِ الْمُؤْمِنِ، إِنَّ أَمْرَهُ كُلَّهُ خَيْرٌ",
            turkishText = "Müminin durumu ne hoştur! Her hali kendisi için hayırdır. Bu durum yalnız mümine mahsustur: Başına sevinecek bir hal geldiğinde şükreder, bu onun için hayır olur. Başına bir sıkıntı geldiğinde sabreder, bu da onun için hayır olur.",
            narrator = "Hz. Suheyb (r.a.)",
            source = "Müslim, Zühd, 64",
            explanation = "İman, insanı hem bollukta şımarıklıktan hem de darlıkta umutsuzluktan koruyan sarsılmaz bir dengedir."
        ),
        HadithEntity(
            id = 13,
            category = "Sabır ve Şükür",
            title = "Gerçek Zenginlik Gönül Zenginliğidir",
            arabicText = "لَيْسَ الغِنَى عَنْ كَثْرَةِ العَرَضِ، وَلَكِنَّ الغِنَى غِنَى النَّفْسِ",
            turkishText = "Zenginlik, mal çokluğu değildir; asıl zenginlik gönül zenginliğidir.",
            narrator = "Hz. Ebû Hüreyre (r.a.)",
            source = "Buhârî, Rikâk, 15; Müslim, Zekât, 120",
            explanation = "Kanaat ve şükür sahibi olan insan, elindekinin kıymetini bilerek gerçek huzura ulaşır."
        ),
        HadithEntity(
            id = 14,
            category = "Sabır ve Şükür",
            title = "Az da Olsa Devamlı Amel",
            arabicText = "أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ",
            turkishText = "Allah katında amellerin en sevimlisi, az da olsa devamlı olanıdır.",
            narrator = "Hz. Âişe (r.a.)",
            source = "Buhârî, Rikâk, 18; Müslim, Müsâfirîn, 218",
            explanation = "Her gün düzenli birkaç sayfa Kur'an okumak veya kısa zikirleri aksatmamak, geçici coşkudan daha bereketlidir."
        ),
        HadithEntity(
            id = 15,
            category = "İlim",
            title = "Kur'an'ı Öğrenen ve Öğretenler",
            arabicText = "خَيْرُكُمْ مَنْ تَعَلَّمَ القُرْآنَ وَعَلَّمَهُ",
            turkishText = "Sizin en hayırlınız, Kur'an'ı öğrenen ve öğretendir.",
            narrator = "Hz. Osman (r.a.)",
            source = "Buhârî, Fezâilü'l-Kur'ân, 21",
            explanation = "Kur'an'ı hem okuyuş hem de anlam ve hayat rehberi olarak öğrenip başkalarına aktarmak en yüce fazilettir."
        ),
        HadithEntity(
            id = 16,
            category = "İlim",
            title = "İlim Yoluna Girene Cennet Yolu Kolaylaşır",
            arabicText = "مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا، سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ",
            turkishText = "Kim ilim elde etmek için bir yola girerse, Allah ona cennete giden yolu kolaylaştırır.",
            narrator = "Hz. Ebû Hüreyre (r.a.)",
            source = "Müslim, Zikir, 38; Ebû Dâvûd, İlim, 1",
            explanation = "Faydalı ilim peşinde koşmak ibadet hükmündedir ve kişiyi hem dünyada hem ahirette yüceltir."
        ),
        HadithEntity(
            id = 17,
            category = "Aile ve Kardeşlik",
            title = "Kendi İçin İstediğini Kardeşi İçin de İstemek",
            arabicText = "لاَ يُؤْمِنُ أَحَدُكُمْ، حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
            turkishText = "Sizden biriniz, kendisi için arzu edip istediğini din kardeşi için de arzu edip istemedikçe kâmil imana eremez.",
            narrator = "Hz. Enes b. Mâlik (r.a.)",
            source = "Buhârî, İmân, 7; Müslim, İmân, 71",
            explanation = "Empati, hasetten arınmak ve başkalarının iyiliğine sevinmek olgun imanın açık göstergesidir."
        ),
        HadithEntity(
            id = 18,
            category = "Aile ve Kardeşlik",
            title = "Ailesine En Hayırlı Olan",
            arabicText = "خَيْرُكُمْ خَيْرُكُمْ لِأَهْلِهِ وَأَنَا خَيْرُكُمْ لِأَهْلِي",
            turkishText = "Sizin en hayırlınız, ailesine karşı en hayırlı olanınızdır. Ben de aileme karşı en hayırlı olanınızım.",
            narrator = "Hz. Âişe (r.a.)",
            source = "Tirmizî, Menâkıb, 63; İbn Mâce, Nikâh, 50",
            explanation = "Güzel ahlakın en gerçek imtihanı, insanın evinin içinde eşine ve çocuklarına gösterdiği nezaket ve merhamettir."
        ),
        HadithEntity(
            id = 19,
            category = "Aile ve Kardeşlik",
            title = "Komşu Hakkı ve Misafire İkram",
            arabicText = "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَاليَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ، وَمَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَاليَوْمِ الآخِرِ فَلْيُكْرِمْ جَارَهُ",
            turkishText = "Allah'a ve ahiret gününe iman eden kimse ya hayır söylesin ya da sussun. Allah'a ve ahiret gününe iman eden komşusuna ikram etsin.",
            narrator = "Hz. Ebû Hüreyre (r.a.)",
            source = "Buhârî, Edeb, 31; Müslim, İmân, 74",
            explanation = "Dili korumak, kırıcı sözden kaçınmak ve komşuya iyi davranmak imanın doğrudan toplumsal yansımasıdır."
        ),
        HadithEntity(
            id = 20,
            category = "Aile ve Kardeşlik",
            title = "Merhamet Etmeyene Merhamet Edilmez",
            arabicText = "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ، ارْحَمُوا مَنْ فِي الأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ",
            turkishText = "Merhamet edenlere Rahmân olan Allah da merhamet eder. Siz yeryüzündekilere merhamet edin ki göktekiler (Allah ve melekleri) de size merhamet etsin.",
            narrator = "Hz. Abdullah b. Amr (r.a.)",
            source = "Ebû Dâvûd, Edeb, 58; Tirmizî, Birr, 16",
            explanation = "İnsanlara, hayvanlara ve tüm yaratılmışlara şefkat göstermek ilâhî rahmete ulaşmanın kapısıdır."
        ),
        HadithEntity(
            id = 21,
            category = "Oruç ve İbadet",
            title = "Oruç Bir Kalkandır",
            arabicText = "الصِّيَامُ جُنَّةٌ، فَلاَ يَرْفُثْ وَلاَ يَجْهَلْ",
            turkishText = "Oruç bir kalkandır. Biriniz oruçlu olduğu gün kötü söz söylemesin ve kavga etmesin. Biri kendisine sataşırsa 'Ben oruçluyum' desin.",
            narrator = "Hz. Ebû Hüreyre (r.a.)",
            source = "Buhârî, Savm, 2; Müslim, Sıyâm, 163",
            explanation = "Oruç yalnızca aç ve susuz kalmak değil; dili, gözü ve öfkeyi kontrol ederek nefsi terbiye etmektir."
        ),
        HadithEntity(
            id = 22,
            category = "Oruç ve İbadet",
            title = "Sadaka Malı Eksiltmez",
            arabicText = "مَا نَقَصَتْ صَدَقَةٌ مِنْ مَالٍ، وَمَا زَادَ اللَّهُ عَبْدًا بِعَفْوٍ إِلَّا عِزًّا",
            turkishText = "Sadaka vermek malı eksiltmez. Allah affeden kulunun şerefini artırır. Kim Allah için tevazu gösterirse Allah onu yüceltir.",
            narrator = "Hz. Ebû Hüreyre (r.a.)",
            source = "Müslim, Birr, 69; Tirmizî, Birr, 82",
            explanation = "Paylaşmak, affetmek ve alçakgönüllü olmak insanı eksiltmez; aksine bereket ve itibar kazandırır."
        ),
        HadithEntity(
            id = 23,
            category = "İman",
            title = "İslam'ın Beş Temeli",
            arabicText = "بُنِيَ الإِسْلاَمُ عَلَى خَمْسٍ: شَهَادَةِ أَنْ لاَ إِلَهَ إِلَّا اللَّهُ وَأَنَّ مُحَمَّدًا رَسُولُ اللَّهِ، وَإِقَامِ الصَّلاَةِ، وَإِيتَاءِ الزَّكَاةِ، وَالحَجِّ، وَصَوْمِ رَمَضَانَ",
            turkishText = "İslam beş esas üzerine kurulmuştur: Allah'tan başka ilâh olmadığına ve Muhammed'in O'nun elçisi olduğuna şehadet etmek, namazı dosdoğru kılmak, zekât vermek, hacca gitmek ve Ramazan orucunu tutmak.",
            narrator = "Hz. Abdullah b. Ömer (r.a.)",
            source = "Buhârî, İmân, 2; Müslim, İmân, 21",
            explanation = "İslam binasının temel sütunlarını özetleyen bu hadis, inanç ile ibadetlerin ayrılmaz bütünlüğünü gösterir."
        ),
        HadithEntity(
            id = 24,
            category = "İman",
            title = "Allah Dış Görünüşe Değil Kalplere Bakar",
            arabicText = "إِنَّ اللَّهَ لاَ يَنْظُرُ إِلَى صُوَرِكُمْ وَأَمْوَالِكُمْ، وَلَكِنْ يَنْظُرُ إِلَى قُلُوبِكُمْ وَأَعْمَالِكُمْ",
            turkishText = "Şüphesiz Allah sizin suretlerinize ve mallarınıza değil, kalplerinize ve amellerinize bakar.",
            narrator = "Hz. Ebû Hüreyre (r.a.)",
            source = "Müslim, Birr, 34; İbn Mâce, Zühd, 9",
            explanation = "Allah katında gerçek değer; statü veya görünüşte değil, temiz bir kalp ve salih amellerdedir."
        ),
        HadithEntity(
            id = 25,
            category = "Ahlak",
            title = "Müslüman, Elinden ve Dilinden Emin Olunan Kimsedir",
            arabicText = "المُسْلِمُ مَنْ سَلِمَ المُسْلِمُونَ مِنْ لِسَانِهِ وَيَدِهِ",
            turkishText = "Gerçek Müslüman, elinden ve dilinden diğer Müslümanların güven içinde olduğu kimsedir.",
            narrator = "Hz. Abdullah b. Amr (r.a.)",
            source = "Buhârî, İmân, 4; Müslim, İmân, 64",
            explanation = "Başkalarına zarar vermemek, kırıcı sözden ve haksızlıktan uzak durmak Müslüman kimliğinin temel ölçüsüdür."
        )
    )
}
