package com.haydinamaza.app.data

import com.haydinamaza.app.model.ZikirItem
import com.haydinamaza.app.model.ZikirPeriod

data class ZikirCategory(
    val id: String,
    val title: String,
    val arabicTitle: String,
    val items: List<ZikirItem>
)

object ZikirCatalog {

    val morningZikirler: List<ZikirItem> = listOf(
        ZikirItem(
            id = "morning_seyyidul_istigfar",
            title = "Seyyidu'l-İstiğfar",
            arabicText = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَىٰ عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            transliteration = "Allahumme ente Rabbi la ilahe illa ente halakteni ve ene abduke ve ene ala ahdike ve va'dike mesteta'tu, euzü bike min şerri ma sana'tu, ebûu leke bi-ni'metike aleyye ve ebûu bi-zenbi fağfirli fe-innehu la yağfiru'z-zunûbe illa ente.",
            turkishMeaning = "Allah'ım! Sen benim Rabbimsin. Senden başka hak ilah yoktur. Beni sen yarattın ve ben senin kulunum. Gücüm yettiğince sana verdiğim söz üzereyim. Yaptıklarımın şerrinden sana sığınırım. Üzerimdeki nimetini itiraf ediyorum, işlediğim günahlarımı kabul ediyorum. Beni bağışla; zira günahları ancak sen bağışlarsın.",
            targetCount = 1,
            sourceCitation = "Sahîh-i Buhârî, 6306",
            period = ZikirPeriod.MORNING
        ),
        ZikirItem(
            id = "morning_asbahna",
            title = "Sabaha Ulaşma Zikri",
            arabicText = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
            transliteration = "Asbahna ve asbahal-mulku lillah, velhamdu lillah, la ilahe illallahu vahdehu la şerike leh, lehul-mulku ve lehul-hamdü ve huve ala kulli şey'in kadir.",
            turkishMeaning = "Mülk devamlı Allah'a ait bir halde sabahladık. Hamd Allah'adır. Allah'tan başka hak ilah yoktur. O tektir ve ortağı yoktur. Mülk O'nundur, hamd O'nadır. O her şeye gücü yetendir.",
            targetCount = 1,
            sourceCitation = "Sahîh-i Müslim, 2723",
            period = ZikirPeriod.MORNING
        ),
        ZikirItem(
            id = "morning_bismillahillezi",
            title = "Korunma Zikri",
            arabicText = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Bismillahillezi la yedurru me'a ismihi şey'un fil-ardı vela fis-semai ve huves-semi'ul-alim.",
            turkishMeaning = "İsminin anılmasıyla yerde ve gökte hiçbir şeyin zarar veremediği Allah'ın adıyla (korunuyorum). O her şeyi işitendir, her şeyi bilendir.",
            targetCount = 3,
            sourceCitation = "Sünen-i Ebû Dâvûd, 5088; Tirmizî, 3388",
            period = ZikirPeriod.MORNING
        ),
        ZikirItem(
            id = "morning_raditu",
            title = "Rıza Zikri",
            arabicText = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا",
            transliteration = "Raditu billahi Rabben, ve bil-İslami dinen, ve bi-Muhammedin sallallahu aleyhi ve selleme nebiyyen.",
            turkishMeaning = "Rab olarak Allah'tan, din olarak İslam'dan, nebi olarak Muhammed (sallallahu aleyhi ve sellem)'den razı oldum.",
            targetCount = 3,
            sourceCitation = "Müsned-i Ahmed, 18967; Ebû Dâvûd, 5072",
            period = ZikirPeriod.MORNING
        ),
        ZikirItem(
            id = "morning_subhanallahi_100",
            title = "Subhanallahi ve bihamdihi",
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            transliteration = "Subhanallahi ve bihamdihi.",
            turkishMeaning = "Allah'ım! Sana hamdederek seni tüm noksanlıklardan tenzih ederim.",
            targetCount = 100,
            sourceCitation = "Sahîh-i Müslim, 2692",
            period = ZikirPeriod.MORNING
        ),
        ZikirItem(
            id = "morning_tehlil_10",
            title = "Tevhid Zikri",
            arabicText = "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
            transliteration = "La ilahe illallahu vahdehu la şerike leh, lehul-mulku ve lehul-hamdü ve huve ala kulli şey'in kadir.",
            turkishMeaning = "Bir ve ortağı olmayan Allah'tan başka hak ilah yoktur. Mülk O'nundur, hamd O'nadır, O'nun her şeye gücü yeter.",
            targetCount = 10,
            sourceCitation = "Sünen-i Ebû Dâvûd, 5077; Sahîh-i Buhârî, 6040",
            period = ZikirPeriod.MORNING
        ),
        ZikirItem(
            id = "morning_istighfar_100",
            title = "Günde 100 İstiğfar ve Tevbe",
            arabicText = "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ",
            transliteration = "Estağfirullahe ve etubu ileyh.",
            turkishMeaning = "Allah'tan bağışlanma diler ve O'na tövbe ederim.",
            targetCount = 100,
            sourceCitation = "Sahîh-i Buhârî, 6307",
            period = ZikirPeriod.MORNING
        )
    )

    val eveningZikirler: List<ZikirItem> = listOf(
        ZikirItem(
            id = "evening_seyyidul_istigfar",
            title = "Seyyidu'l-İstiğfar",
            arabicText = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَىٰ عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            transliteration = "Allahumme ente Rabbi la ilahe illa ente halakteni ve ene abduke ve ene ala ahdike ve va'dike mesteta'tu, euzü bike min şerri ma sana'tu, ebûu leke bi-ni'metike aleyye ve ebûu bi-zenbi fağfirli fe-innehu la yağfiru'z-zunûbe illa ente.",
            turkishMeaning = "Allah'ım! Sen benim Rabbimsin. Senden başka hak ilah yoktur. Beni sen yarattın ve ben senin kulunum. Gücüm yettiğince sana verdiğim söz üzereyim. Yaptıklarımın şerrinden sana sığınırım. Üzerimdeki nimetini itiraf ediyorum, işlediğim günahlarımı kabul ediyorum. Beni bağışla; zira günahları ancak sen bağışlarsın.",
            targetCount = 1,
            sourceCitation = "Sahîh-i Buhârî, 6306",
            period = ZikirPeriod.EVENING
        ),
        ZikirItem(
            id = "evening_emseyna",
            title = "Akşama Ulaşma Zikri",
            arabicText = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
            transliteration = "Emseyna ve emsel-mulku lillah, velhamdu lillah, la ilahe illallahu vahdehu la şerike leh, lehul-mulku ve lehul-hamdü ve huve ala kulli şey'in kadir.",
            turkishMeaning = "Mülk devamlı Allah'a ait bir halde akşamladık. Hamd Allah'adır. Allah'tan başka hak ilah yoktur. O tektir ve ortağı yoktur. Mülk O'nundur, hamd O'nadır. O her şeye gücü yetendir.",
            targetCount = 1,
            sourceCitation = "Sahîh-i Müslim, 2723",
            period = ZikirPeriod.EVENING
        ),
        ZikirItem(
            id = "evening_euzu_bikelimatillah",
            title = "Akşam Korunma Zikri",
            arabicText = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            transliteration = "Euzu bi-kelimatillahit-tammati min şerri ma halak.",
            turkishMeaning = "Allah'ın tam olan kelimeleriyle yarattıklarının şerrinden O'na sığınırım.",
            targetCount = 3,
            sourceCitation = "Sahîh-i Müslim, 2709",
            period = ZikirPeriod.EVENING
        ),
        ZikirItem(
            id = "evening_bismillahillezi",
            title = "Belâ ve Musibetlerden Korunma",
            arabicText = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Bismillahillezi la yedurru me'a ismihi şey'un fil-ardı vela fis-semai ve huves-semi'ul-alim.",
            turkishMeaning = "İsminin anılmasıyla yerde ve gökte hiçbir şeyin zarar veremediği Allah'ın adıyla (korunuyorum). O her şeyi işitendir, her şeyi bilendir.",
            targetCount = 3,
            sourceCitation = "Sünen-i Ebû Dâvûd, 5088; Tirmizî, 3388",
            period = ZikirPeriod.EVENING
        ),
        ZikirItem(
            id = "evening_subhanallahi_100",
            title = "Subhanallahi ve bihamdihi",
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            transliteration = "Subhanallahi ve bihamdihi.",
            turkishMeaning = "Allah'ım! Sana hamdederek seni tüm noksanlıklardan tenzih ederim.",
            targetCount = 100,
            sourceCitation = "Sahîh-i Müslim, 2692",
            period = ZikirPeriod.EVENING
        )
    )

    private val mergedMorning: List<ZikirItem> = (morningZikirler + (ExtraZikirCollections.featuredTopCategories.firstOrNull { it.id == "taybe_morning" }?.items ?: emptyList())).distinctBy { it.title.trim().lowercase() }
    private val mergedEvening: List<ZikirItem> = (eveningZikirler + (ExtraZikirCollections.featuredTopCategories.firstOrNull { it.id == "taybe_evening" }?.items ?: emptyList())).distinctBy { it.title.trim().lowercase() }

    val categories: List<ZikirCategory> = listOfNotNull(
        ExtraZikirCollections.featuredTopCategories.firstOrNull { it.id == "kuran_hadis_dualar" }
    ) + listOf(
        ZikirCategory("morning", "Sabah Zikirleri", "أذكار الصباح", mergedMorning),
        ZikirCategory("evening", "Akşam Zikirleri", "أذكار المساء", mergedEvening),
        ZikirCategory(
            id = "after_prayer",
            title = "Namaz Sonrası Tesbihat",
            arabicTitle = "أذكار بعد الصلاة",
            items = listOf(
                ZikirItem("ap_subhanallah", "Subhanallah", "سُبْحَانَ اللَّهِ", "Subhanallah", "Allah'ı tüm noksanlıklardan tenzih ederim.", 33, "Sahîh-i Müslim, 597"),
                ZikirItem("ap_elhamdulillah", "Elhamdulillah", "الْحَمْدُ لِلَّهِ", "Elhamdulillah", "Hamd Allah'a mahsustur.", 33, "Sahîh-i Müslim, 597"),
                ZikirItem("ap_allahu_ekber", "Allahu Ekber", "اللَّهُ أَكْبَرُ", "Allahu Ekber", "Allah en büyüktür.", 33, "Sahîh-i Müslim, 597"),
                ZikirItem("ap_tehlil", "100'ü Tamamlama Zikri", "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ", "La ilahe illallahu vahdehu la şerike leh, lehul-mulku ve lehul-hamdü ve huve ala kulli şey'in kadir.", "Allah'tan başka hak ilah yoktur, O tektir, ortağı yoktur.", 1, "Sahîh-i Müslim, 597")
            )
        ),
        ZikirCategory(
            id = "sleep",
            title = "Uyku Zikirleri",
            arabicTitle = "أذكار النوم",
            items = listOf(
                ZikirItem("sleep_1", "Uyurken Okunacak Zikir", "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا", "Bismikellahümme emutu ve ahya.", "Allah'ım! Senin isminle ölür (uyur) ve senin isminle dirilirim.", 1, "Sahîh-i Buhârî, 6324"),
                ZikirItem("sleep_2", "Kıyamet Azabından Korunma", "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ", "Allahumme kıni azabeke yevme teb'asu ıbadek.", "Allah'ım! Kullarını dirilteceğin gün beni azabından koru.", 3, "Sünen-i Ebû Dâvûd, 5045")
            )
        ),
        ZikirCategory(
            id = "wakeup",
            title = "Uyanma Zikirleri",
            arabicTitle = "أذكار الاستيقاظ من النوم",
            items = listOf(
                ZikirItem("wake_1", "Uyanınca Okunan Zikir", "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ", "Elhamdulillahillezi ahyana ba'de ma ematena ve ileyhin-nuşûr.", "Bizi öldürdükten (uyuttuktan) sonra dirilten Allah'a hamdolsun. Dönüş de yalnızca O'nadır.", 1, "Sahîh-i Buhârî, 6312")
            )
        ),
        ZikirCategory(
            id = "clothes",
            title = "Elbise Giyme Duaları",
            arabicTitle = "دعاء لبس الثوب",
            items = listOf(
                ZikirItem("clothes_wear", "Elbise Giyerken", "الْحَمْدُ لِلَّهِ الَّذِي كَسَانِي هَٰذَا الثَّوْبَ وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ", "Elhamdulillahillezi kesani hazes-sevbe ve razakanihi min ğayri havlin minni ve la kuvveh.", "Bana bu elbiseyi giydiren ve benden bir güç ve kuvvet olmaksızın onu bana rızık olarak veren Allah'a hamdolsun.", 1, "Sünen-i Ebû Dâvûd, 4023")
            )
        ),
        ZikirCategory(
            id = "toilet_enter",
            title = "Tuvalete Girme Duası",
            arabicTitle = "دعاء دخول الخلاء",
            items = listOf(
                ZikirItem("te_1", "Tuvalete Girerken", "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْخُبُثِ وَالْخَبَائِثِ", "Allahumme inni euzü bike minel-hubüsi vel-habais.", "Allah'ım! Pislikten ve erkek-dişi şeytanların şerrinden sana sığınırım.", 1, "Sahîh-i Buhârî, 142; Müslim, 375")
            )
        ),
        ZikirCategory(
            id = "toilet_exit",
            title = "Tuvaletten Çıkma Duası",
            arabicTitle = "دعاء الخروج من الخلاء",
            items = listOf(
                ZikirItem("tx_1", "Tuvaletten Çıkarken", "غُفْرَانَكَ", "Gufranek.", "Allah'ım! Senin bağışlamanı dilerim.", 1, "Sünen-i Ebû Dâvûd, 30; Tirmizî, 7")
            )
        ),
        ZikirCategory(
            id = "wudu",
            title = "Abdest Öncesi ve Sonrası",
            arabicTitle = "الذكر قبل الوضوء وبعده",
            items = listOf(
                ZikirItem("wudu_before", "Abdest Öncesi", "بِسْمِ اللَّهِ", "Bismillah.", "Allah'ın adıyla.", 1, "Sünen-i Ebû Dâvûd, 101"),
                ZikirItem("wudu_after", "Abdest Sonrası", "أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ", "Eşhedü en la ilahe illallahu vahdehu la şerike leh ve eşhedü enne Muhammeden abdühu ve rasûluh.", "Şahitlik ederim ki Allah'tan başka hak ilah yoktur ve Muhammed O'nun kulu ve rasûlüdür.", 1, "Sahîh-i Müslim, 234")
            )
        ),
        ZikirCategory(
            id = "home_io",
            title = "Evden Çıkış ve Eve Giriş",
            arabicTitle = "الذكر عند الخروج والدخول",
            items = listOf(
                ZikirItem("home_out", "Evden Çıkarken", "بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", "Bismillah, tevekkeltu alallah, ve la havle ve la kuvvete illa billah.", "Allah'ın adıyla, Allah'a tevekkül ettim. Güç ve kuvvet yalnızca Allah'tandır.", 1, "Sünen-i Ebû Dâvûd, 5095; Tirmizî, 3426"),
                ZikirItem("home_in", "Eve Girerken", "بِسْمِ اللَّهِ وَلَجْنَا، وَبِسْمِ اللَّهِ خَرَجْنَا، وَعَلَى اللَّهِ رَبِّنَا تَوَكَّلْنَا", "Bismillahi velecna, ve bismillahi haracna, ve alallahi Rabbina tevekkelna.", "Allah'ın adıyla girdik, Allah'ın adıyla çıktık ve Rabbimiz Allah'a tevekkül ettik.", 1, "Sünen-i Ebû Dâvûd, 5096")
            )
        ),
        ZikirCategory(
            id = "mosque",
            title = "Camiye Giriş ve Çıkış Duaları",
            arabicTitle = "دعاء دخول المسجد والخروج منه",
            items = listOf(
                ZikirItem("mosque_in", "Camiye Girerken", "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ", "Allahummeftah li ebvabe rahmetik.", "Allah'ım! Bana rahmet kapılarını aç.", 1, "Sahîh-i Müslim, 713"),
                ZikirItem("mosque_out", "Camiden Çıkarken", "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ", "Allahumme inni es'elüke min fadlik.", "Allah'ım! Senden lütfunu dilerim.", 1, "Sahîh-i Müslim, 713")
            )
        ),
        ZikirCategory(
            id = "adhan_zikir",
            title = "Ezan Zikirleri",
            arabicTitle = "أذكار الآذان",
            items = listOf(
                ZikirItem("adhan_after", "Ezan Sonrası Dua", "اللَّهُمَّ رَبَّ هَٰذِهِ الدَّعْوَةِ التَّامَّةِ، وَالصَّلَاةِ الْقَائِمَةِ، آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ، وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ", "Allahumme Rabbe hazihid-da'vetit-tammeti ves-salatil-kaimeh, ati Muhammedenil-vesilete vel-fadileh, veb'ashu makamen mahmûdenillezi va'adteh.", "Ey bu eksiksiz davetin ve kılınacak namazın Rabbi olan Allah'ım! Muhammed'e vesileyi ve fazileti ver; O'nu kendisine vaat ettiğin Makam-ı Mahmud'a ulaştır.", 1, "Sahîh-i Buhârî, 614")
            )
        ),
        ZikirCategory(
            id = "salah_ruku_sujud",
            title = "Namazda İftitah, Rükû ve Secde",
            arabicTitle = "أذكار الاستفتاح والركوع والسجود",
            items = listOf(
                ZikirItem("salah_iftitah", "Subhaneke (İftitah)", "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ، وَتَبَارَكَ اسْمُكَ، وَتَعَالَى جَدُّكَ، وَلَا إِلَٰهَ غَيْرُكَ", "Subhanekellahümme ve bihamdik, ve tebarekesmük, ve teala ceddük, ve la ilahe ğayruk.", "Allah'ım! Seni hamdinle tenzih ederim. Senin adın mubarektir, şanın yücedir ve senden başka ilah yoktur.", 1, "Ebû Dâvûd, 775; Tirmizî, 243"),
                ZikirItem("salah_ruku", "Rükû Tesbihi", "سُبْحَانَ رَبِّيَ الْعَظِيمِ", "Subhane Rabbiyel-Azim.", "Yüce Rabbimi tüm noksanlıklardan tenzih ederim.", 3, "Sahîh-i Müslim, 772"),
                ZikirItem("salah_sujud", "Secde Tesbihi", "سُبْحَانَ رَبِّيَ الْأَعْلَى", "Subhane Rabbiyel-A'la.", "En yüce Rabbimi tüm noksanlıklardan tenzih ederim.", 3, "Sahîh-i Müslim, 772")
            )
        ),
        ZikirCategory(
            id = "istikhara",
            title = "İstihare Namazı Duası",
            arabicTitle = "دعاء صلاة الاستخارة",
            items = listOf(
                ZikirItem("istikhara_1", "İstihare Duası", "اللَّهُمَّ إِنِّي أَسْتَخِيرُكَ بِعِلْمِكَ، وَأَسْتَقْدِرُكَ بِقُدْرَتِكَ، وَأَسْأَلُكَ مِنْ فَضْلِكَ الْعَظِيمِ", "Allahumme inni estehiruke bi-ılmik, ve estakdiruke bi-kudretik, ve es'elüke min fadlikel-azim.", "Allah'ım! İlminle senden hayır diliyorum, kudretinle senden güç istiyorum ve senin büyük lütfundan niyaz ediyorum.", 1, "Sahîh-i Buhârî, 1162")
            )
        ),
        ZikirCategory(
            id = "food",
            title = "Yemek Öncesi ve Sonrası",
            arabicTitle = "أذكار الطعام والشراب",
            items = listOf(
                ZikirItem("food_before", "Yemekten Önce", "بِسْمِ اللَّهِ", "Bismillah.", "Allah'ın adıyla.", 1, "Sahîh-i Buhârî, 5376"),
                ZikirItem("food_after", "Yemekten Sonra", "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَٰذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ", "Elhamdulillahillezi et'ameni haza ve razakanihi min ğayri havlin minni ve la kuvveh.", "Bana bunu yediren ve benden bir güç ve kuvvet olmaksızın onu bana rızık veren Allah'a hamdolsun.", 1, "Ebû Dâvûd, 4023; Tirmizî, 3458")
            )
        ),
        ZikirCategory(
            id = "iftar_fasting",
            title = "İftar ve Hilâl Duaları",
            arabicTitle = "دعاء الإفطار ورؤية الهلال",
            items = listOf(
                ZikirItem("iftar_1", "Oruç Açarken (İftar)", "ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ", "Zehebez-zameü vebtelletil-urûku ve sebetel-ecru inşaallah.", "Susuzluk gitti, damarlar ıslandı ve inşallah ecir sabit oldu.", 1, "Sünen-i Ebû Dâvûd, 2357"),
                ZikirItem("hilal_1", "Hilâli Görünce", "اللَّهُمَّ أَهِلَّهُ عَلَيْنَا بِالْيُمْنِ وَالْإِيمَانِ، وَالسَّلَامَةِ وَالْإِسْلَامِ، رَبِّي وَرَبُّكَ اللَّهُ", "Allahumme ehillehu aleyna bil-yumni vel-iman, ves-selameti vel-İslam, Rabbi ve Rabbükellah.", "Allah'ım! Bu ayı bize bereket, iman, selamet ve İslam ile getir. Benim de Rabbim senin de Rabbin Allah'tır.", 1, "Sünen-i Tirmizî, 3451")
            )
        ),
        ZikirCategory(
            id = "travel",
            title = "Yolculuk ve Taşıta Binme",
            arabicTitle = "دعاء السفر والركوب",
            items = listOf(
                ZikirItem("travel_ride", "Taşıta Binerken", "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَىٰ رَبِّنَا لَمُنْقَلِبُونَ", "Subhanellezi sehhara lena haza ve ma kunna lehu mukrinin ve inna ila Rabbina lemunkalibûn.", "Bunu bizim hizmetimize veren Allah'ı tenzih ederiz; yoksa bizim buna gücümüz yetmezdi. Şüphesiz biz Rabbimize döneceğiz.", 1, "Sahîh-i Müslim, 1342"),
                ZikirItem("travel_return", "Yolculuktan Dönüşte", "آيِبُونَ تَائِبُونَ عَابِدُونَ لِرَبِّنَا حَامِدُونَ", "Ayibûne taibûne abidûne li-Rabbina hamidûn.", "Dönenleriz, tövbe edenleriz, kulluk edenleriz ve Rabbimize hamd edenleriz.", 1, "Sahîh-i Buhârî, 1797")
            )
        ),
        ZikirCategory(
            id = "market",
            title = "Çarşı ve Pazara Girerken",
            arabicTitle = "دعاء دخول السوق",
            items = listOf(
                ZikirItem("market_in", "Çarşıya Girince", "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ يُحْيِي وَيُمِيتُ وَهُوَ حَيٌّ لَا يَمُوتُ", "La ilahe illallahu vahdehu la şerike leh, lehul-mulku ve lehul-hamdü yuhyi ve yumitu ve huve hayyun la yemût.", "Allah'tan başka hak ilah yoktur; O tektir, ortağı yoktur. Dirilten ve öldüren O'dur ve O ölmeyen diridir.", 1, "Sünen-i Tirmizî, 3428")
            )
        ),
        ZikirCategory(
            id = "weather",
            title = "Yağmur, Rüzgâr ve Gök Gürültüsü",
            arabicTitle = "أذكار المطر والريح والرعد",
            items = listOf(
                ZikirItem("rain_see", "Yağmur Yağarken", "اللَّهُمَّ صَيِّبًا نَافِعًا", "Allahumme sayyiben nafi'a.", "Allah'ım! Faydalı ve bereketli bir yağmur ver.", 1, "Sahîh-i Buhârî, 1032"),
                ZikirItem("thunder", "Gök Gürlediğinde", "سُبْحَانَ الَّذِي يُسَبِّحُ الرَّعْدُ بِحَمْدِهِ وَالْمَلَائِكَةُ مِنْ خِيفَتِهِ", "Subhanellezi yusebbihur-ra'dü bi-hamdihi vel-melaiketü min hifetih.", "Gök gürültüsünün hamd ile, meleklerin de korkusundan tesbih ettiği Allah'ı tenzih ederim.", 1, "Muvatta, 1800")
            )
        ),
        ZikirCategory(
            id = "distress",
            title = "Kaygı, Üzüntü ve Sıkıntı",
            arabicTitle = "دعاء الهم والحزن والكرب",
            items = listOf(
                ZikirItem("distress_1", "Sıkıntı Anında", "لَا إِلَٰهَ إِلَّا اللَّهُ الْعَظِيمُ الْحَلِيمُ، لَا إِلَٰهَ إِلَّا اللَّهُ رَبُّ الْعَرْشِ الْعَظِيمِ", "La ilahe illallahul-Azimul-Halim, la ilahe illallahu Rabbül-Arşil-Azim.", "Azîm ve Halîm olan Allah'tan başka ilah yoktur. Yüce Arş'ın Rabbi olan Allah'tan başka ilah yoktur.", 1, "Sahîh-i Buhârî, 6346; Müslim, 2730"),
                ZikirItem("distress_2", "Zorlukta Okunacak Dua", "اللَّهُمَّ لَا سَهْلَ إِلَّا مَا جَعَلْتَهُ سَهْلًا، وَأَنْتَ تَجْعَلُ الْحَزْنَ إِذَا شِئْتَ سَهْلًا", "Allahumme la sehle illa ma cealtehu sehla, ve ente tec'alül-hazne iza şi'te sehla.", "Allah'ım! Senin kolaylaştırdığından başka kolaylık yoktur. Sen dilersen zoru da kolaylaştırırsın.", 1, "İbn Hibbân, 974")
            )
        ),
        ZikirCategory(
            id = "debt",
            title = "Borçtan Kurtulma ve Rızık",
            arabicTitle = "دعاء قضاء الدين",
            items = listOf(
                ZikirItem("debt_1", "Borç İçin Dua", "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ", "Allahummekfini bi-halalike an haramik, ve ağnini bi-fadlike ammen sivak.", "Allah'ım! Helalinle beni haramından koru ve lütfunla beni senden başkasına muhtaç etme.", 1, "Sünen-i Tirmizî, 3563")
            )
        ),
        ZikirCategory(
            id = "waswasa_anger",
            title = "Öfke ve Vesveseye Karşı",
            arabicTitle = "دعاء الغضب والوسوسة",
            items = listOf(
                ZikirItem("anger_1", "Öfkelenince", "أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ", "Euzu billahi mineş-şeytanir-racim.", "Kovulmuş şeytandan Allah'a sığınırım.", 1, "Sahîh-i Buhârî, 6115; Müslim, 2610")
            )
        ),
        ZikirCategory(
            id = "sick_visit",
            title = "Hasta Ziyareti ve Şifa",
            arabicTitle = "الدعاء للمريض والرقية",
            items = listOf(
                ZikirItem("sick_1", "Hastaya Okunacak Dua", "لَا بَأْسَ طَهُورٌ إِنْ شَاءَ اللَّهُ", "La be'se tahûrun inşaallah.", "Geçmiş olsun, inşallah günahlara kefaret ve temizliktir.", 1, "Sahîh-i Buhârî, 3616"),
                ZikirItem("pain_1", "Beden Ağrısı İçin", "أَعُوذُ بِاللَّهِ وَقُدْرَتِهِ مِنْ شَرِّ مَا أَجِدُ وَأُحَاذِرُ", "Euzu billahi ve kudretihi min şerri ma ecidu ve uhazir.", "Hissettiğim ve sakındığım acının şerrinden Allah'a ve kudretine sığınırım.", 7, "Sahîh-i Müslim, 2202")
            )
        ),
        ZikirCategory(
            id = "council_kaffarah",
            title = "Meclis Keffareti (Sohbet Sonu)",
            arabicTitle = "كفارة المجلس",
            items = listOf(
                ZikirItem("council_1", "Meclisten Kalkarken", "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ، أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا أَنْتَ، أَسْتَغْفِرُكَ وَأَتُوبُ إِلَيْكَ", "Subhanekellahümme ve bihamdik, eşhedü en la ilahe illa ente, estağfiruke ve etûbu ileyk.", "Allah'ım! Seni hamdinle tenzih ederim. Senden başka ilah olmadığına şahitlik eder, senden bağışlanma diler ve sana tövbe ederim.", 1, "Ebû Dâvûd, 4857; Tirmizî, 3433")
            )
        ),
        ZikirCategory(
            id = "sneeze_greeting",
            title = "Hapşırma ve Selamlaşma",
            arabicTitle = "دعاء العطاس وإفشاء السلام",
            items = listOf(
                ZikirItem("sneeze_1", "Hapşırınca", "الْحَمْدُ لِلَّهِ", "Elhamdulillah.", "Hamd Allah'adır.", 1, "Sahîh-i Buhârî, 6224")
            )
        ),
        ZikirCategory(
            id = "istighfar_repentance",
            title = "İstiğfar ve Tövbe Duaları",
            arabicTitle = "الاستغفار والتوبة",
            items = listOf(
                ZikirItem("istighfar_100", "Günde 100 İstiğfar", "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ", "Estağfirullahe ve etûbu ileyh.", "Allah'tan bağışlanma diler ve O'na tövbe ederim.", 100, "Sahîh-i Buhârî, 6307")
            )
        )
    )

    data class ZikirVirtueReminder(
        val title: String,
        val message: String,
        val source: String
    )

    data class FridayDeedItem(
        val title: String,
        val timing: String,
        val description: String,
        val source: String
    )


    // Zikirle ilgili 30 Ayet + 30 Hadis = 60 fazilet havuzu (aynı gün içinde her bitişte farklı biri çıkar)
    val dailyZikirVirtues30: List<ZikirVirtueReminder> = listOf(
        // --- 30 AYET ---
        ZikirVirtueReminder("Bakara Sûresi, 152", "Beni anın ki ben de sizi anayım. Bana şükredin, sakın nankörlük etmeyin.", "Kur'ân-ı Kerîm • Bakara, 152"),
        ZikirVirtueReminder("Ra'd Sûresi, 28", "Bilesiniz ki, kalpler ancak Allah'ı anmakla huzur bulur.", "Kur'ân-ı Kerîm • Ra'd, 28"),
        ZikirVirtueReminder("Ahzâb Sûresi, 41-42", "Ey iman edenler! Allah'ı çokça zikredin. O'nu sabah akşam tesbih edin.", "Kur'ân-ı Kerîm • Ahzâb, 41-42"),
        ZikirVirtueReminder("Ahzâb Sûresi, 35", "Allah'ı çokça zikreden erkekler ve zikreden kadınlar için Allah büyük bir bağışlama ve mükâfat hazırlamıştır.", "Kur'ân-ı Kerîm • Ahzâb, 35"),
        ZikirVirtueReminder("Ankebût Sûresi, 45", "Elbette Allah'ı zikretmek en büyük ibadettir. Allah yaptıklarınızı bilir.", "Kur'ân-ı Kerîm • Ankebût, 45"),
        ZikirVirtueReminder("Tâhâ Sûresi, 14", "Şüphesiz ben Allah'ım. Benden başka ilah yoktur. Bana kulluk et ve beni anmak için namaz kıl.", "Kur'ân-ı Kerîm • Tâhâ, 14"),
        ZikirVirtueReminder("A'râf Sûresi, 205", "Rabbini içinden yalvararak ve korkarak, yüksek olmayan bir sesle sabah akşam zikret; gafillerden olma.", "Kur'ân-ı Kerîm • A'râf, 205"),
        ZikirVirtueReminder("Cum'a Sûresi, 10", "Allah'ın lütfundan rızık arayın ve Allah'ı çokça zikredin ki kurtuluşa eresiniz.", "Kur'ân-ı Kerîm • Cum'a, 10"),
        ZikirVirtueReminder("Âl-i İmrân Sûresi, 191", "Onlar ayaktayken, otururken ve yanları üzerine yatarken Allah'ı zikrederler.", "Kur'ân-ı Kerîm • Âl-i İmrân, 191"),
        ZikirVirtueReminder("Nisâ Sûresi, 103", "Namazı kıldığınızda ayakta, otururken ve yan yatarken Allah'ı zikredin.", "Kur'ân-ı Kerîm • Nisâ, 103"),
        ZikirVirtueReminder("Enfâl Sûresi, 45", "Ey iman edenler! Bir toplulukla karşılaştığınızda sebat edin ve Allah'ı çokça anın ki kurtuluşa eresiniz.", "Kur'ân-ı Kerîm • Enfâl, 45"),
        ZikirVirtueReminder("Kehf Sûresi, 24", "Unuttuğun zaman Rabbini zikret ve: 'Umarım Rabbim beni bundan daha doğru olana ulaştırır' de.", "Kur'ân-ı Kerîm • Kehf, 24"),
        ZikirVirtueReminder("Müzzemmil Sûresi, 8", "Rabbinin adını zikret ve bütün gönlünle O'na yönel.", "Kur'ân-ı Kerîm • Müzzemmil, 8"),
        ZikirVirtueReminder("İnsân Sûresi, 25", "Sabah akşam Rabbinin adını zikret.", "Kur'ân-ı Kerîm • İnsân, 25"),
        ZikirVirtueReminder("A'lâ Sûresi, 14-15", "Arınan ve Rabbinin adını anıp namaz kılan kimse kesinlikle kurtuluşa ermiştir.", "Kur'ân-ı Kerîm • A'lâ, 14-15"),
        ZikirVirtueReminder("Kâf Sûresi, 39", "Güneşin doğmasından önce de batmasından önce de Rabbini hamd ile tesbih et.", "Kur'ân-ı Kerîm • Kâf, 39"),
        ZikirVirtueReminder("Tûr Sûresi, 48-49", "Rabbini hamd ile tesbih et. Gecenin bir bölümünde ve yıldızların batışından sonra da O'nu tesbih et.", "Kur'ân-ı Kerîm • Tûr, 48-49"),
        ZikirVirtueReminder("İsrâ Sûresi, 44", "Yedi gök, yer ve bunlarda bulunan her şey O'nu tesbih eder. O'nu hamd ile tesbih etmeyen hiçbir şey yoktur.", "Kur'ân-ı Kerîm • İsrâ, 44"),
        ZikirVirtueReminder("Rûm Sûresi, 17-18", "Akşama girdiğinizde ve sabaha erdiğinizde Allah'ı tesbih edin. Hamd yalnızca O'na mahsustur.", "Kur'ân-ı Kerîm • Rûm, 17-18"),
        ZikirVirtueReminder("Hadîd Sûresi, 16", "İman edenlerin kalplerinin Allah'ı anmaya ve inen hakka karşı saygıyla yumuşama zamanı gelmedi mi?", "Kur'ân-ı Kerîm • Hadîd, 16"),
        ZikirVirtueReminder("Münâfikûn Sûresi, 9", "Ey iman edenler! Mallarınız ve çocuklarınız sizi Allah'ı zikretmekten alıkoymasın.", "Kur'ân-ı Kerîm • Münâfikûn, 9"),
        ZikirVirtueReminder("Nûr Sûresi, 37", "Onları ne ticaret ne de alışveriş Allah'ı zikretmekten, namaz kılmaktan ve zekât vermekten alıkoyar.", "Kur'ân-ı Kerîm • Nûr, 37"),
        ZikirVirtueReminder("Zümer Sûresi, 23", "Sonra derileri ve kalpleri Allah'ın zikrine karşı yumuşar ve yatışır.", "Kur'ân-ı Kerîm • Zümer, 23"),
        ZikirVirtueReminder("Hac Sûresi, 34", "Kendilerine rızık olarak verdiği kurbanlık hayvanlar üzerine Allah'ın adını ansınlar.", "Kur'ân-ı Kerîm • Hac, 34"),
        ZikirVirtueReminder("Sâffât Sûresi, 143-144", "Eğer (Yûnus) Allah'ı tesbih edenlerden olmasaydı, insanların diriltileceği güne kadar balığın karnında kalırdı.", "Kur'ân-ı Kerîm • Sâffât, 143-144"),
        ZikirVirtueReminder("Tâhâ Sûresi, 130", "Güneşin doğuşundan önce ve batışından önce Rabbini hamd ile tesbih et.", "Kur'ân-ı Kerîm • Tâhâ, 130"),
        ZikirVirtueReminder("Hicr Sûresi, 98", "Sen Rabbini hamd ile tesbih et ve secde edenlerden ol.", "Kur'ân-ı Kerîm • Hicr, 98"),
        ZikirVirtueReminder("Furkan Sûresi, 58", "Ölümsüz ve daima diri olan Allah'a tevekkül et ve O'nu hamd ile tesbih et.", "Kur'ân-ı Kerîm • Furkan, 58"),
        ZikirVirtueReminder("Feth Sûresi, 9", "Allah'a ve Rasûlü'ne iman edesiniz, O'na saygı gösteresiniz ve sabah akşam O'nu tesbih edesiniz.", "Kur'ân-ı Kerîm • Feth, 9"),
        ZikirVirtueReminder("Vâkıa Sûresi, 96", "Öyleyse o büyük Rabbinin adını tesbih et.", "Kur'ân-ı Kerîm • Vâkıa, 96"),
        // --- 30 HADİS ---
        ZikirVirtueReminder("Diri ile Ölü Misali", "Rabbini zikreden ile zikretmeyen kimsenin misali, diri ile ölünün misali gibidir.", "Sahîh-i Buhârî, 6407"),
        ZikirVirtueReminder("Kulum Beni Andıkça", "Allah Teâlâ buyurur ki: Ben kulumun beni zannettiği gibiyim ve beni zikrettiği sürece onunla beraberim.", "Sahîh-i Buhârî, 7405; Sahîh-i Müslim, 2675"),
        ZikirVirtueReminder("En Hayırlı Amel", "Size amellerinizin en hayırlısını, Rabbinizin katında en temiz olanını haber vereyim mi? Allah'ı zikretmektir.", "Sünen-i Tirmizî, 3377"),
        ZikirVirtueReminder("Dilde Hafif, Mizanda Ağır", "Dile hafif, mizanda ağır, Rahmân'a sevgili iki söz vardır: Subhanallahi ve bihamdihi, Subhanallahil-Azim.", "Sahîh-i Buhârî, 6406"),
        ZikirVirtueReminder("Müferridûn Öne Geçti", "Müferridûn öne geçti! Onlar Allah'ı çokça zikreden erkekler ve Allah'ı çokça zikreden kadınlardır.", "Sahîh-i Müslim, 2676"),
        ZikirVirtueReminder("Cennetin Hazinesi", "Lâ havle ve lâ kuvvete illâ billâh demek cennet hazinelerinden bir hazinedir.", "Sahîh-i Buhârî, 4205"),
        ZikirVirtueReminder("Dünyadan Daha Hayırlı", "Subhanallah, Elhamdulillah, La ilahe illallah ve Allahu Ekber demem, üzerine güneşin doğduğu her şeyden benim için daha sevimlidir.", "Sahîh-i Müslim, 2695"),
        ZikirVirtueReminder("Dilin Zikirle Islak Olsun", "Dilin her daim Allah'ın zikriyle ıslak (yaş) olsun.", "Sünen-i Tirmizî, 3375"),
        ZikirVirtueReminder("Meleklerin Kuşattığı Meclis", "Bir topluluk Allah'ı zikretmek üzere oturursa melekler onları kuşatır, rahmet onları kaplar ve üzerlerine sekînet iner.", "Sahîh-i Müslim, 2700"),
        ZikirVirtueReminder("Cennet Bahçeleri", "Cennet bahçelerine uğradığınızda oradan faydalanın. Cennet bahçeleri zikir halkalarıdır.", "Sünen-i Tirmizî, 3510"),
        ZikirVirtueReminder("Günahların Bağışlanması", "Kim günde yüz defa 'Subhanallahi ve bihamdihi' derse, deniz köpüğü kadar bile olsa günahları bağışlanır.", "Sahîh-i Buhârî, 6405"),
        ZikirVirtueReminder("En Faziletli Zikir", "Zikrin en faziletlisi 'Lâ ilâhe illallâh', duanın en faziletlisi 'Elhamdülillâh'tır.", "Sünen-i Tirmizî, 3383"),
        ZikirVirtueReminder("Mîzanı Dolduran Söz", "Elhamdulillah sözü mîzanı doldurur; Subhanallah ve Elhamdulillah ise göklerle yerin arasını doldurur.", "Sahîh-i Müslim, 223"),
        ZikirVirtueReminder("Günde Yüz İstiğfar", "Ey insanlar! Allah'a tövbe edin; zira ben günde yüz defa Allah'a tövbe ve istiğfar ediyorum.", "Sahîh-i Müslim, 2702"),
        ZikirVirtueReminder("On Salavata Yüz Rahmet", "Kim bana bir defa salavat getirirse, Allah ona on rahmet eder, on günahını siler ve onu on derece yükseltir.", "Sünen-i Nesâî, 1297"),
        ZikirVirtueReminder("Cennette Hurma Ağacı", "Kim 'Subhanallahil-Azim ve bihamdihi' derse, onun için cennette bir hurma ağacı dikilir.", "Sünen-i Tirmizî, 3464"),
        ZikirVirtueReminder("Kalbin Cilası", "Her şeyin bir cilası vardır; kalplerin cilası da Allah'ı zikretmektir.", "Beyhakî, Şuabü'l-Îmân"),
        ZikirVirtueReminder("İnsanın Kurtuluşu", "Âdemoğlu, Allah'ın azabından kendisini Allah'ı zikretmekten daha çok kurtaracak bir amel işlememiştir.", "Sünen-i İbn Mâce, 3790"),
        ZikirVirtueReminder("Gündüz ve Gece Koruma", "Sabah ve akşam İhlâs, Felak ve Nâs sûrelerini üçer defa okumak seni her şerden korur.", "Sünen-i Ebû Dâvûd, 5082"),
        ZikirVirtueReminder("Şeytana Karşı Kalkan", "Günde yüz defa 'La ilahe illallahu vahdehu la şerike leh...' diyen kimse akşama kadar şeytandan korunur.", "Sahîh-i Buhârî, 3293"),
        ZikirVirtueReminder("En Büyük Zikir: Sabır ve Şükür", "Müminin hali ne hoştur! Hayırla karşılaşırsa şükreder hayır olur, darlıkla karşılaşırsa sabreder yine hayır olur.", "Sahîh-i Müslim, 2999"),
        ZikirVirtueReminder("Gafletten Uzak Kalp", "Allah'ı zikredenler arasında O'nu gizlice anıp gözleri yaşaran kimse kıyamette Arş'ın gölgesindedir.", "Sahîh-i Buhârî, 660"),
        ZikirVirtueReminder("Zikrin Bereketi", "Evlerinizde Allah'ı anın; içinde Allah zikredilen ev ile zikredilmeyen evin misali diri ile ölü gibidir.", "Sahîh-i Müslim, 779"),
        ZikirVirtueReminder("Allah'a En Sevimli Dört Söz", "Allah'a en sevimli dört söz vardır: Subhanallah, Elhamdulillah, La ilahe illallah, Allahu Ekber.", "Sahîh-i Müslim, 2137"),
        ZikirVirtueReminder("Her Tesbih Bir Sadaka", "Her tesbih (Subhanallah) bir sadakadır, her tekbir bir sadakadır, her hamd bir sadakadır ve her tehlil bir sadakadır.", "Sahîh-i Müslim, 1006"),
        ZikirVirtueReminder("Cennet Ağaçları", "Cennetin toprağı güzel, suyu tatlıdır; orası düz bir arazidir ve fidanları 'Subhanallah, Elhamdulillah, La ilahe illallah, Allahu Ekber'dir.", "Sünen-i Tirmizî, 3462"),
        ZikirVirtueReminder("Gıyabında Duanın Kabulü", "Müslümanın din kardeşi arkasından yaptığı dua kabul olunur; başucunda görevli bir melek vardır.", "Sahîh-i Müslim, 2733"),
        ZikirVirtueReminder("İstiğfara Devam", "Kim istiğfara devam ederse Allah ona her darlıktan bir çıkış, her üzüntüden bir ferahlık verir.", "Sünen-i Ebû Dâvûd, 1518"),
        ZikirVirtueReminder("Sabah Akşam Yeterlilik", "Kim sabah akşam yedi defa 'Hasbiyallahu la ilahe illa hu...' derse Allah dünya ve ahiret işlerinde ona kâfi gelir.", "Sünen-i Ebû Dâvûd, 5081"),
        ZikirVirtueReminder("Meclis Kefareti", "Bir meclisten kalkarken 'Subhanekellahumme ve bihamdike...' diyen kimsenin o meclisteki kusurları bağışlanır.", "Sünen-i Tirmizî, 3433")
    )

    fun virtueForCycleDay(context: android.content.Context): ZikirVirtueReminder {
        val sp = context.getSharedPreferences("mustakim_virtue_cycle", android.content.Context.MODE_PRIVATE)
        val idx = sp.getInt("idx", 0)
        return dailyZikirVirtues30[idx % dailyZikirVirtues30.size]
    }

    fun advanceVirtueCycleDay(context: android.content.Context): ZikirVirtueReminder {
        val sp = context.getSharedPreferences("mustakim_virtue_cycle", android.content.Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val threeDaysMs = 3L * 24L * 60L * 60L * 1000L
        val eligible = dailyZikirVirtues30.indices.filter { idx ->
            val lastShown = sp.getLong("shown_ts_$idx", 0L)
            now - lastShown >= threeDaysMs
        }
        val chosenIdx = if (eligible.isNotEmpty()) {
            eligible.random(kotlin.random.Random(now))
        } else {
            dailyZikirVirtues30.indices.minByOrNull { sp.getLong("shown_ts_$it", 0L) } ?: 0
        }
        sp.edit().putLong("shown_ts_$chosenIdx", now).putInt("idx", chosenIdx).apply()
        return dailyZikirVirtues30[chosenIdx]
    }

    val virtueReminders: List<ZikirVirtueReminder> = listOf(
        ZikirVirtueReminder("Zikrin Fazileti — Kalbin Hayatı", "Rabbini zikreden ile zikretmeyen kimsenin misali, diri ile ölünün misali gibidir.", "Sahîh-i Buhârî, 6407"),
        ZikirVirtueReminder("Mizanda Ağır İki Kelime", "Dile hafif, mizanda ağır, Rahmân'a sevgili iki kelime: 'Subhanallahi ve bihamdihi, Subhanallahil-azim.'", "Sahîh-i Buhârî, 6406; Müslim, 2694"),
        ZikirVirtueReminder("Dilin Zikirle Islak Kalsın", "Rasûlullah ﷺ: 'Dilin daima Allah'ın zikriyle ıslak kalsın' buyurdu.", "Sünen-i Tirmizî, 3375"),
        ZikirVirtueReminder("Allah'a En Sevimli Sözler", "Allah'a en sevimli dört söz: Subhanallah, Elhamdulillah, La ilahe illallah, Allahu Ekber.", "Sahîh-i Müslim, 2137"),
        ZikirVirtueReminder("Günahların Bağışlanması", "Kim günde yüz defa 'Subhanallahi ve bihamdihi' derse, günahları deniz köpüğü kadar bile olsa silinir.", "Sahîh-i Buhârî, 6405; Müslim, 2691"),
        ZikirVirtueReminder("Günde 100 İstiğfar Sünneti", "Rasûlullah ﷺ: 'Ey insanlar! Allah'a tövbe edin; zira ben günde yüz defa Allah'a tövbe ve istiğfar ediyorum' buyurdu.", "Sahîh-i Müslim, 2702"),
        ZikirVirtueReminder("Beni Anın Ki Sizi Anayım", "Allah Teâlâ buyuruyor: 'Beni anın ki ben de sizi anayım. Bana şükredin, sakın nankörlük etmeyin.'", "Bakara Sûresi, 2:152"),
        ZikirVirtueReminder("Kalplerin Huzuru", "Bilesiniz ki, kalpler ancak Allah'ı anmakla huzur bulur.", "Ra'd Sûresi, 13:28"),
        ZikirVirtueReminder("Allah'ı Çokça Anın", "Ey iman edenler! Allah'ı çokça anın ve O'nu sabah akşam tesbih edin.", "Ahzâb Sûresi, 33:41-42"),
        ZikirVirtueReminder("İçten ve Korkarak Zikir", "Rabbini, sabah akşam, yüksek olmayan bir sesle, kendi kendine, ürpererek ve yalvararak an; gafillerden olma.", "A'râf Sûresi, 7:205"),
        ZikirVirtueReminder("Zikreden Erkek ve Kadınlara Müjde", "Allah'ı çokça zikreden erkekler ve zikreden kadınlar için Allah büyük bir bağışlama ve büyük bir mükâfat hazırlamıştır.", "Ahzâb Sûresi, 33:35"),
        ZikirVirtueReminder("Allah'ın Zikri En Büyüktür", "Muhakkak ki namaz hayasızlıktan ve kötülükten alıkoyar. Allah'ı zikretmek ise elbette en büyük ibadettir.", "Ankebût Sûresi, 29:45"),
        ZikirVirtueReminder("Cennet Hazinesi", "'La havle ve la kuvvete illa billah' sözü, cennet hazinelerinden bir hazinedir.", "Sahîh-i Buhârî, 6409; Müslim, 2704"),
        ZikirVirtueReminder("En Hayırlı ve Temiz Amel", "Size amellerinizin en hayırlısını ve Rabbiniz katında en temiz olanını haber vereyim mi? O, Allah Teâlâ'yı çokça zikretmektir.", "Sünen-i Tirmizî, 3377"),
        ZikirVirtueReminder("Kulum Beni Andıkça Onunlayım", "Allah Teâlâ buyurur: 'Ben kulumun beni zannettiği gibiyim; beni andığı zaman onunla beraberim.'", "Sahîh-i Buhârî, 7405; Müslim, 2675"),
        ZikirVirtueReminder("En Faziletli Zikir ve Dua", "Zikrin en faziletlisi 'La ilahe illallah', duanın en faziletlisi ise 'Elhamdulillah'tır.", "Sünen-i Tirmizî, 3383; İbn Mâce, 3800"),
        ZikirVirtueReminder("Meş'ar-i Harâm'da Zikir", "Arafat'tan indiğiniz zaman Meş'ar-i Harâm'da Allah'ı zikredin; sizi doğru yola ilettiği gibi siz de O'nu anın.", "Bakara Sûresi, 2:198"),
        ZikirVirtueReminder("Hac Menâsikinden Sonra Zikir", "Hac ibadetlerinizi bitirdiğinizde, atalarınızı andığınız gibi, hatta ondan daha kuvvetli bir şekilde Allah'ı anın.", "Bakara Sûresi, 2:200"),
        ZikirVirtueReminder("Sayılı Günlerde Zikir", "Sayılı günlerde Allah'ı zikredin.", "Bakara Sûresi, 2:203"),
        ZikirVirtueReminder("Akşam Sabah Tesbih", "Rabbini çokça an; akşam ve sabah O'nu tesbih et.", "Âl-i İmrân Sûresi, 3:41"),
        ZikirVirtueReminder("Ayakta, Otururken ve Yan Yatarken Zikir", "Onlar ayakta dururken, otururken ve yanları üzerine yatarken Allah'ı anarlar; göklerin ve yerin yaratılışı üzerinde tefekkür ederler.", "Âl-i İmrân Sûresi, 3:191"),
        ZikirVirtueReminder("Namazdan Sonra Her Hâlde Zikir", "Namazı kıldığınızda gerek ayakta, gerek otururken ve gerek yan yatarken Allah'ı zikredin.", "Nisâ Sûresi, 4:103"),
        ZikirVirtueReminder("Mü'minlerin Kalbinin Ürpermesi", "Mü'minler ancak o kimselerdir ki, Allah anıldığı zaman kalpleri ürperir, O'nun ayetleri kendilerine okunduğunda imanları artar.", "Enfâl Sûresi, 8:2"),
        ZikirVirtueReminder("Sebat ve Çokça Zikir", "Ey iman edenler! Bir toplulukla karşılaştığınızda sebat edin ve Allah'ı çokça anın ki kurtuluşa eresiniz.", "Enfâl Sûresi, 8:45"),
        ZikirVirtueReminder("En Güzel İsimlerle Zikir ve Dua", "En güzel isimler Allah'ındır. O hâlde O'na o güzel isimlerle dua edin.", "A'râf Sûresi, 7:180"),
        ZikirVirtueReminder("Unuttuğunda Rabbini An", "Unuttuğun zaman Rabbini an ve 'Umarım Rabbim beni bundan daha doğru bir yola iletir' de.", "Kehf Sûresi, 18:24"),
        ZikirVirtueReminder("Zikir İçin Namaz Kılmak", "Şüphesiz ben Allah'ım; benden başka ilah yoktur. Bana kulluk et ve beni anmak için namaz kıl.", "Tâhâ Sûresi, 20:14"),
        ZikirVirtueReminder("Çokça Tesbih ve Zikir", "Seni çokça tesbih edelim ve Seni çokça analım diye...", "Tâhâ Sûresi, 20:33-34"),
        ZikirVirtueReminder("Zikirden Yüz Çevirmenin Sonucu", "Kim benim zikrimden yüz çevirirse, şüphesiz onun için dar bir geçim vardır ve kıyamet günü onu kör olarak haşrederiz.", "Tâhâ Sûresi, 20:124"),
        ZikirVirtueReminder("Güneş Doğmadan ve Batmadan Tesbih", "Güneşin doğmasından ve batmasından önce Rabbini hamd ile tesbih et; gecenin bir kısmında ve gündüzün etrafında da tesbih et ki hoşnut olasın.", "Tâhâ Sûresi, 20:130"),
        ZikirVirtueReminder("Mescitlerde Allah'ın Adının Anılması", "Allah'ın yüceltilmesine ve içlerinde adının anılmasına izin verdiği evlerde, sabah akşam O'nu tesbih eden öyle kimseler vardır ki ticaret ve alışveriş onları Allah'ı anmaktan alıkoymaz.", "Nûr Sûresi, 24:36-37"),
        ZikirVirtueReminder("Allah'ı Çokça Ananlar İçin Güzel Örnek", "Andolsun, Allah'ın Resûlünde sizin için; Allah'a ve ahiret gününe kavuşmayı umanlar ve Allah'ı çokça ananlar için güzel bir örnek vardır.", "Ahzâb Sûresi, 33:21"),
        ZikirVirtueReminder("Kur'an ve Zikirle Kalplerin Yumuşaması", "Sonra onların derileri ve kalpleri Allah'ın zikrine karşı yumuşar.", "Zümer Sûresi, 39:23"),
        ZikirVirtueReminder("Akşam ve Sabah Hamd ile Tesbih", "Sen sabret! Allah'ın vaadi gerçektir. Günahın için bağışlanma dile; akşam ve sabah Rabbini hamd ile tesbih et.", "Mü'min Sûresi, 40:55"),
        ZikirVirtueReminder("Gündüz ve Gece Tesbih", "Güneşin doğuşundan önce de batışından önce de Rabbini hamd ile tesbih et. Gecenin bir bölümünde ve secdelerin ardından da O'nu tesbih et.", "Kâf Sûresi, 50:39-40"),
        ZikirVirtueReminder("Kalkarken ve Gece Tesbih", "Rabbinin hükmüne sabret; çünkü sen bizim gözlerimizin önündesin. Kalktığın zaman Rabbini hamd ile tesbih et; gecenin bir kısmında ve yıldızların batışından sonra da O'nu tesbih et.", "Tûr Sûresi, 52:48-49"),
        ZikirVirtueReminder("Kalplerin Allah'ın Zikriyle Huşu Duyması", "İman edenlerin Allah'ı anma ve O'ndan inen hakikat karşısında kalplerinin ürpermesi zamanı gelmedi mi?", "Hadîd Sûresi, 57:16"),
        ZikirVirtueReminder("Zikri Unutmanın Tehlikesi", "Şeytan onları hâkimiyeti altına almış, kendilerine Allah'ı anmayı unutturmuştur.", "Mücâdele Sûresi, 58:19"),
        ZikirVirtueReminder("Cuma Namazı ve Allah'ın Zikri", "Ey iman edenler! Cuma günü namaz için çağrı yapıldığında Allah'ı anmaya koşun... Namaz kılınınca yeryüzüne dağılın, Allah'ın lütfundan arayın ve Allah'ı çokça anın ki kurtuluşa eresiniz.", "Cum'a Sûresi, 62:9-10"),
        ZikirVirtueReminder("Malların ve Evlatların Zikre Engel Olmaması", "Ey iman edenler! Mallarınız ve çocuklarınız sizi Allah'ı anmaktan alıkoymasın. Kim bunu yaparsa işte onlar ziyana uğrayanlardır.", "Münâfikûn Sûresi, 63:9"),
        ZikirVirtueReminder("Rabbinin Adını Anıp O'na Yönelmek", "Rabbinin adını an ve bütün gönlünle O'na yönel.", "Müzzemmil Sûresi, 73:8"),
        ZikirVirtueReminder("Sabah Akşam İsimle Zikir", "Sabah akşam Rabbinin adını an. Gecenin bir kısmında O'na secde et ve gece boyunca O'nu tesbih et.", "İnsân Sûresi, 76:25-26"),
        ZikirVirtueReminder("Arınıp Rabbinin Adını Anan Kurtulur", "Arınan ve Rabbinin adını anıp namaz kılan kimse mutlaka kurtuluşa ermiştir.", "A'lâ Sûresi, 87:14-15"),
        ZikirVirtueReminder("On Köle Azat Etme Sevabı", "Kim günde yüz defa 'La ilahe illallahu vahdehu la şerike leh...' derse, ona on köle azat etmiş gibi sevap verilir ve yüz iyilik yazılır.", "Sahîh-i Buhârî, 3293; Müslim, 2691"),
        ZikirVirtueReminder("Zikir Meclislerine Rahmet", "Bir topluluk Allah'ı zikretmek üzere oturursa, melekler onları kuşatır, rahmet onları kaplar ve üzerlerine sekînet iner.", "Sahîh-i Müslim, 2700"),
        ZikirVirtueReminder("Dünyadan Daha Hayırlı Söz", "Subhanallah, Elhamdulillah, La ilahe illallah ve Allahu Ekber demem, üzerine güneşin doğduğu her şeyden benim için daha sevimlidir.", "Sahîh-i Müslim, 2695"),
        ZikirVirtueReminder("Müferridûn Yarışı Geçti", "Allah'ı çokça zikreden erkekler ve çokça zikreden kadınlar (müferridûn), yarışta herkesi geçtiler.", "Sahîh-i Müslim, 2676")
    )

    val fridayDeeds: List<FridayDeedItem> = listOf(
        FridayDeedItem("1. Cuma Çağrısına İcabet ve Alışverişi Bırakma", "Cuma Ezanı Vakti", "Ey iman edenler! Cuma günü namaz için çağrı yapıldığı zaman, hemen Allah'ın zikrine koşun ve alışverişi bırakın.", "Cum'a Sûresi, 62:9"),
        FridayDeedItem("2. Cuma Guslü Almak", "Cuma Sabahı / Namaz Öncesi", "Cuma günü gusül abdesti almak, ergenlik çağına ulaşmış her Müslüman için kuvvetli bir sünnet ve vecibedir.", "Sahîh-i Buhârî, 877; Müslim, 846"),
        FridayDeedItem("3. Güzel Koku, Misvak ve Temiz Elbise", "Cuma Namazına Çıkarken", "Gusledip temizlenmek, misvak kullanmak, güzel koku sürünmek ve en güzel temiz elbiseyi giyip camiye gitmek sünnettir.", "Sahîh-i Buhârî, 880, 883"),
        FridayDeedItem("4. Camiye Erken Gitmek", "Zevalden Önce (İlk Saatler)", "İlk saatte giden deve, ikinci saatte giden sığır, üçüncü saatte giden koç, dördüncü saatte giden tavuk, beşinci saatte giden yumurta tasadduk etmiş gibi ecir alır.", "Sahîh-i Buhârî, 881; Müslim, 850"),
        FridayDeedItem("5. Kehf Sûresini Okumak", "Cuma Gecesi veya Cuma Günü", "Kim Cuma günü Kehf Sûresini okursa, iki Cuma arasında kendisi için bir nur parlar.", "Hâkim, 2/399; Beyhakî, 3/249 (Sahih)"),
        FridayDeedItem("6. Rasûlullah ﷺ'e Çokça Salavat Getirmek", "Cuma Günü ve Gecesi Boyunca", "Şüphesiz Allah ve melekleri Peygamber'e salat ediyorlar. Ey iman edenler! Siz de O'na salat ve selam getirin. Cuma günü getirilen salavatlar O'na arz olunur.", "Ahzâb Sûresi, 33:56; Ebû Dâvûd, 1047"),
        FridayDeedItem("7. İcabet (Dua Kabul) Saatini Gözetmek", "İkindi Sonrası Güneş Batımına Kadar / Minber-Namaz Arası", "Cuma gününde öyle bir saat vardır ki, bir Müslüman kul namazda Allah'tan hayırlı bir şey isterse Allah mutlaka ona verir. Bu vakti özellikle ikindi sonrası son saatte arayın.", "Sahîh-i Buhârî, 935; Müslim, 852; Ebû Dâvûd, 1048"),
        FridayDeedItem("8. Hutbeyi Sessizce Dinlemek", "İmam Minbere Çıktığında", "İmam hutbe okurken yanındakine 'sus' bile desen boş söz söylemiş olursun; hutbe esnasında tam bir sükûnetle dinlemek gerekir.", "Sahîh-i Buhârî, 934; Müslim, 851"),
        FridayDeedItem("9. Sabah Namazında Secde ve İnsan Sûreleri", "Cuma Sabah Namazı", "Rasûlullah ﷺ Cuma günü sabah namazında Secde ve İnsan (Dehr) sûrelerini okurdu.", "Sahîh-i Buhârî, 891; Müslim, 880"),
        FridayDeedItem("10. Yürüyerek Camiye Gitmek", "Cuma Namazına Giderken", "Kim Cuma günü yıkanır, erken çıkar, binek yerine yürüyerek gider, imama yakın oturur ve boş konuşmazsa her adımına bir yıllık nafile oruç ve gece namazı sevabı yazılır.", "Sünen-i Ebû Dâvûd, 345; Tirmizî, 496"),
        FridayDeedItem("11. Cuma Sonrası 4 Rekât Sünnet", "Cuma Namazından Sonra", "Cuma namazını kıldığınızda arkasından dört rekât (veya evde iki rekât) sünnet namaz kılın.", "Sahîh-i Müslim, 881; Buhârî, 937")
    )

    fun forPeriod(period: ZikirPeriod): List<ZikirItem> =
        if (period == ZikirPeriod.MORNING) morningZikirler else eveningZikirler
}
