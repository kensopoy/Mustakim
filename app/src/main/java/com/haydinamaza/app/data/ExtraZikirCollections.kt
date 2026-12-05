package com.haydinamaza.app.data

import com.haydinamaza.app.model.ZikirItem

object ExtraZikirCollections {
    val featuredTopCategories: List<ZikirCategory> = listOf(
        ZikirCategory(
            id = "taybe_morning",
            title = "Sabah Zikirleri",
            arabicTitle = "أَذْكَارُ الصَّبَاحِ",
            items = listOf(
        ZikirItem(
            id = "taybe_s1",
            title = "Âyete'l-Kürsî (Sabah)",
            arabicText = "اللَّهُ لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ مَنْ ذَا الَّذِي يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ وَلَا يُحِيطُونَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ وَلَا يَئُودُهُ حِفْظُهُمَا وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            transliteration = "Allâhu lâ ilâhe illâ huvel hayyul kayyûm, lâ te'huzuhû sinetun velâ nevm...",
            turkishMeaning = "Allah, Kendisinden başka hak ilah olmayan, Hayy (diri) ve Kayyum'dur. Kendisine ne uyku gelir ne de uyuklama. Göklerde ve yerde ne varsa O'nundur... O yücedir, büyüktür.",
            sourceCitation = "Bakara Sûresi: 255 • Sabah-Akşam Zikirleri",
            targetCount = 1
        ),
        ZikirItem(
            id = "taybe_s2",
            title = "İhlâs, Felak ve Nâs Sûreleri (Sabah)",
            arabicText = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ قُلْ أَعُوذُ بِرَبِّ النَّاسِ",
            transliteration = "Kul huvallâhu ehad... Kul eûzu birabbil felak... Kul eûzu birabbin nâs...",
            turkishMeaning = "De ki: O Allah birdir... Yaratıklarının şerrinden tan yerini ağartan Rabbe sığınırım... İnsanların Rabbi, hükümdarı ve ilahı olan Allah'a sığınırım.",
            sourceCitation = "İhlâs, Felak, Nâs Sûreleri • Sabah-Akşam Zikirleri",
            targetCount = 3
        ),
        ZikirItem(
            id = "taybe_s3",
            title = "Asbahnâ ve Asbahal Mülkü Lillâh (Sabah)",
            arabicText = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            transliteration = "Asbahnâ ve asbahal mulku lillâhi velhamdu lillâh, lâ ilâhe illallâhu vahdehû lâ şerîke leh...",
            turkishMeaning = "Mülk Allah'a ait olduğu halde sabahladık. Hamd Allah'adır. Allah'tan başka hak ilah yoktur. Rabbim! Senden bugünde olan ve bugünden sonraki hayrı isterim; bugünün şerrinden, tembellikten, cehennem ve kabir azabından Sana sığınırım.",
            sourceCitation = "Müslim (4/2088) • Sabah-Akşam Zikirleri (s.11-12)",
            targetCount = 1
        ),
        ZikirItem(
            id = "taybe_s4",
            title = "Allâhumme Bike Asbahnâ",
            arabicText = "اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ",
            transliteration = "Allâhumme bike asbahnâ ve bike emseynâ ve bike nahyâ ve bike nemûtu ve ileyken nuşûr.",
            turkishMeaning = "Allah'ım! Senin nimetin, koruman ve zikrin ile sabahlarız ve akşamlarız. Senin yardımınla yaşar ve Senin yardımınla ölürüz. Dönüş yalnızca Sana'dır.",
            sourceCitation = "Tirmizî (5/466), Sahîh-i Tirmizî (3/142) • s.12",
            targetCount = 1
        ),
        ZikirItem(
            id = "taybe_s5",
            title = "Seyyidü'l-İstiğfâr (Sabah)",
            arabicText = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            transliteration = "Allâhumme ente rabbî lâ ilâhe illâ ente halaktenî ve ene abduke...",
            turkishMeaning = "Allah'ım! Sen benim Rabbimsin. Senden başka hak ilah yoktur. Beni Sen yarattın ve ben Senin kulunum. Gücüm yettiğince Sana verdiğim söz üzereyim. Günahlarımı kabul ediyorum, beni bağışla.",
            sourceCitation = "Buhârî (7/150) • s.13",
            targetCount = 1
        ),
        ZikirItem(
            id = "taybe_s6",
            title = "Sabah Nimet Şükrü",
            arabicText = "اللَّهُمَّ مَا أَصْبَحَ بِي مِنْ نِعْمَةٍ أَوْ بِأَحَدٍ مِنْ خَلْقِكَ فَمِنْكَ وَحْدَكَ لَا شَرِيكَ لَكَ، فَلَكَ الْحَمْدُ وَلَكَ الشُّكْرُ",
            transliteration = "Allâhumme mâ asbaha bî min ni'metin ev bi ehadin min halkıke feminke vahdeke lâ şerîke lek, felekel hamdu ve lekeş şukr.",
            turkishMeaning = "Allah'ım! Benim veya kullarından birisinin yanında sabaha çıkan her nimet yalnızca Sendendir. Senin ortağın yoktur. Hamd de şükür de yalnızca Sana'dır.",
            sourceCitation = "Ebû Dâvûd (4/318), Nesâî (h.7) • s.14",
            targetCount = 1
        ),
        ZikirItem(
            id = "taybe_s7",
            title = "Nefsin ve Şeytanın Şerrinden Sığınma (Sabah)",
            arabicText = "اللَّهُمَّ عَالِمَ الْغَيْبِ وَالشَّهَادَةِ فَاطِرَ السَّمَاوَاتِ وَالْأَرْضِ، رَبَّ كُلِّ شَيْءٍ وَمَلِيكَهُ، أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا أَنْتَ، أَعُوذُ بِكَ مِنْ شَرِّ نَفْسِي، وَمِنْ شَرِّ الشَّيْطَانِ وَشِرْكِهِ",
            transliteration = "Allâhumme âlimel ğaybi veş şehâdeti fâtıras semâvâti vel ard...",
            turkishMeaning = "Gizli ve aşikârı bilen, göklerin ve yerin yaratıcısı Allah'ım! Nefsimin şerrinden, şeytanın ve şirkinin şerrinden, nefsime kötülük etmekten Sana sığınırım.",
            sourceCitation = "Tirmizî, Ebû Dâvûd • s.15",
            targetCount = 1
        ),
        ZikirItem(
            id = "taybe_s8",
            title = "Dünya ve Ahirette Af ve Âfiyet Duası (Sabah)",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ، اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي دِينِي وَدُنْيَايَ وَأَهْلِي وَمَالِي",
            transliteration = "Allâhumme innî es'elukel afve vel âfiyete fid dunyâ vel âhireh...",
            turkishMeaning = "Allah'ım! Dünya ve ahirette Senden af ve âfiyet dilerim. Dinim, dünyam, ailem ve malım hakkında Senden af ve âfiyet dilerim. Beni her yönden gelecek belâlara karşı koru.",
            sourceCitation = "Ebû Dâvûd, İbn Mâce • s.16-17",
            targetCount = 1
        ),
        ZikirItem(
            id = "taybe_s9",
            title = "Yâ Hayy Yâ Kayyûm (Sabah)",
            arabicText = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ أَصْلِحْ لِي شَأْنِي كُلَّهُ وَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ",
            transliteration = "Yâ Hayyu yâ Kayyûmu birahmetike esteğîs, aslıh lî şe'nî kullehû velâ tekilnî ilâ nefsî tarfete ayn.",
            turkishMeaning = "Ya Hayy, ya Kayyum! Senin rahmetinle yardım dilerim. Bütün işlerimi düzelt ve göz açıp kapatıncaya kadar bile olsa beni nefsime bırakma.",
            sourceCitation = "Hâkim (1/545), Sahîhu't-Terğîb (1/273) • s.17",
            targetCount = 1
        ),
        ZikirItem(
            id = "taybe_s10",
            title = "İslâm Fıtratı & Faydalı İlim Duası (Sabah)",
            arabicText = "أَصْبَحْنَا عَلَى فِطْرَةِ الْإِسْلَامِ وَعَلَى كَلِمَةِ الْإِخْلَاصِ... اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا وَرِزْقًا طَيِّبًا وَعَمَلًا مُتَقَبَّلًا",
            transliteration = "Asbahnâ alâ fıtratil islâm... Allâhumme innî es'eluke ilmen nâfian ve rızkan tayyiben ve amelen mutekabbelâ.",
            turkishMeaning = "İslâm fıtratı, ihlas kelimesi ve Nebimiz Muhammed ﷺ'in dini üzere sabahladık. Allah'ım! Senden faydalı ilim, helal rızık ve kabul olunan amel dilerim.",
            sourceCitation = "Ahmed (3/406), İbn Mâce (h.925) • s.19-20",
            targetCount = 1
        ),
        ZikirItem(
            id = "taybe_s11",
            title = "Bismillâhillezî Lâ Yedurru (Sabah)",
            arabicText = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Bismillâhillezî lâ yedurru measmihî şey'un fil ardı velâ fis semâi ve huves semîul alîm.",
            turkishMeaning = "İsmiyle yerde ve gökte hiçbir şeyin zarar veremediği Allah'ın adıyla sığınırım. O hakkıyla işiten ve her şeyi bilendir.",
            sourceCitation = "Ebû Dâvûd (4/323), Tirmizî (5/465) • s.20",
            targetCount = 3
        ),
        ZikirItem(
            id = "taybe_s12",
            title = "Radîtu Billâhi Rabben (Sabah)",
            arabicText = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا",
            transliteration = "Radîtu billâhi rabben ve bil islâmi dînen ve bi Muhammedin sallallâhu aleyhi ve selleme nebiyyâ.",
            turkishMeaning = "Rab olarak Allah'tan, din olarak İslâm'dan, nebi olarak Muhammed ﷺ'den razı oldum.",
            sourceCitation = "Ahmed (4/337), Ebû Dâvûd (4/418) • s.21",
            targetCount = 3
        ),
        ZikirItem(
            id = "taybe_s13",
            title = "Sübhânallâhi ve Bihamdihî (Sabah)",
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            transliteration = "Sübhânallâhi ve bihamdihî.",
            turkishMeaning = "Allah'a hamd ederek O'nu tüm noksanlıklardan tenzih ederim.",
            sourceCitation = "Müslim (4/2071) • s.25",
            targetCount = 100
        ),
        ZikirItem(
            id = "taybe_s14",
            title = "Günde 100 Defa Tehlil ve İstiğfar",
            arabicText = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ • أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ",
            transliteration = "Lâ ilâhe illallâhu vahdehû lâ şerîke leh... Estağfirullâhe ve etûbu ileyh.",
            turkishMeaning = "Allah'tan başka hak ilah yoktur, O birdir, mülk ve hamd O'nundur. Allah'tan mağfiret diler ve O'na tövbe ederim.",
            sourceCitation = "Buhârî (4/95), Müslim (4/2071, 2702) • s.24-26",
            targetCount = 100
        )
            )
        ),
        ZikirCategory(
            id = "taybe_evening",
            title = "Akşam Zikirleri",
            arabicTitle = "أَذْكَارُ الْمَسَاءِ",
            items = listOf(
        ZikirItem(
            id = "taybe_a1",
            title = "Âyete'l-Kürsî, İhlâs, Felak, Nâs (Akşam)",
            arabicText = "اللَّهُ لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ...",
            transliteration = "Allâhu lâ ilâhe illâ huvel hayyul kayyûm... (Âyete'l-Kürsî 1x, İhlâs-Felak-Nâs 3x)",
            turkishMeaning = "Akşamları Âyete'l-Kürsî 1 kere; İhlâs, Felak ve Nâs sûreleri 3'er kere okunur.",
            sourceCitation = "Sabah-Akşam Zikirleri",
            targetCount = 1
        ),
        ZikirItem(
            id = "taybe_a2",
            title = "Emseynâ ve Emsel Mülkü Lillâh (Akşam)",
            arabicText = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ...",
            transliteration = "Emseynâ ve emsel mulku lillâhi velhamdu lillâh...",
            turkishMeaning = "Mülk Allah'a ait olduğu halde akşamladık. Hamd Allah'adır. Rabbim! Senden bu gecenin ve sonrasının hayrını isterim; şerrinden Sana sığınırım.",
            sourceCitation = "Müslim (4/2088) • s.34-35",
            targetCount = 1
        ),
        ZikirItem(
            id = "taybe_a3",
            title = "Allâhumme Bike Emseynâ",
            arabicText = "اللَّهُمَّ بِكَ أَمْسَيْنَا وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ",
            transliteration = "Allâhumme bike emseynâ ve bike asbahnâ ve bike nahyâ ve bike nemûtu ve ileykel masîr.",
            turkishMeaning = "Allah'ım! Senin nimetinle akşamlarız ve sabahlarız. Senin yardımınla yaşar ve ölürüz. Dönüş yalnızca Sana'dır.",
            sourceCitation = "Tirmizî (5/466) • s.35",
            targetCount = 1
        ),
        ZikirItem(
            id = "taybe_a4",
            title = "Eûzu Bikelimâtillâhit-Tâmmât (Akşam)",
            arabicText = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            transliteration = "Eûzu bikelimâtillâhit tâmmâti min şerri mâ halak.",
            turkishMeaning = "Yarattıklarının şerrinden Allah'ın eksiksiz sözlerine sığınırım.",
            sourceCitation = "Müslim • s.43",
            targetCount = 3
        ),
        ZikirItem(
            id = "taybe_a5",
            title = "Bismillâhillezî Lâ Yedurru & Radîtu Billâhi (Akşam)",
            arabicText = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Bismillâhillezî lâ yedurru measmihî şey'un fil ardı velâ fis semâi ve huves semîul alîm.",
            turkishMeaning = "İsmiyle yerde ve gökte hiçbir şeyin zarar veremediği Allah'ın adıyla sığınırım. O hakkıyla işiten ve her şeyi bilendir.",
            sourceCitation = "Ebû Dâvûd (4/323), Tirmizî (5/465) • s.43-44",
            targetCount = 3
        ),
        ZikirItem(
            id = "taybe_a6",
            title = "Sübhânallâhi ve Bihamdihî (Akşam)",
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            transliteration = "Sübhânallâhi ve bihamdihî.",
            turkishMeaning = "Allah'a hamd ederek O'nu tüm noksanlıklardan tenzih ederim.",
            sourceCitation = "Müslim (4/2071) • s.48",
            targetCount = 100
        )
            )
        ),
        ZikirCategory(
            id = "kuran_hadis_dualar",
            title = "Kur'an ve Hadislerde Geçen Dualar",
            arabicTitle = "أَدْعِيَةٌ مِنَ الْقُرْآنِ وَالسُّنَّةِ",
            items = listOf(
        ZikirItem(
            id = "khd_1",
            title = "Fatiha Sûresi 1-5. Ayetler",
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ ۝ الرَّحْمَٰنِ الرَّحِيمِ ۝ مَالِكِ يَوْمِ الدِّينِ ۝ إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ ۝ اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ ۝ صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
            transliteration = "Bismillahirrahmânirrahîm. Elhamdü lillâhi rabbil'alemin. Errahmânir'rahim. Mâliki yevmiddin. İyyâke na'budü ve iyyâke neste'în. İhdinessırâtel müstakîm. Sırâtellezine en'amte aleyhim ğayrilmağdûbi aleyhim ve leddâllîn.",
            turkishMeaning = "Rahmân ve rahîm olan Allah’ın adıyla. Hamd (övme ve övülme), âlemlerin Rabbi Allah’a mahsustur. O, rahmândır ve rahîmdir. Ceza gününün mâlikidir. (Rabbimiz!) Ancak sana kulluk ederiz ve yalnız senden medet umarız. Bize doğru yolu göster. Kendilerine lütuf ve ikramda bulunduğun kimselerin yolunu; gazaba uğramışların ve sapmışların yolunu değil!",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.1)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_2",
            title = "Bakara Sûresi: 67. Âyet",
            arabicText = "أَعُوذُ بِاللَّهِ أَنْ أَكُونَ مِنَ الْجَاهِلِينَ",
            transliteration = "...Eûzu billâhi en ekûne minel câhilîn.",
            turkishMeaning = "“...Cahillerden olmaktan Allah’a sığınırım.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.1)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_3",
            title = "Bakara Sûresi: 127. Âyet",
            arabicText = "رَبَّنَا تَقَبَّلْ مِنَّا ۖ إِنَّكَ أَنْتَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Rabbenâ tekabbel minnâ inneke entessemiy’ul’aliym.",
            turkishMeaning = "\"...Ey Rabbimiz! Bizden kabul buyur! Şüphesiz sen hakkıyla işitensin, hakkıyla bilensin.\"",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.2)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_4",
            title = "Bakara Sûresi: 128. Âyet",
            arabicText = "رَبَّنَا وَاجْعَلْنَا مُسْلِمَيْنِ لَكَ وَمِنْ ذُرِّيَّتِنَا أُمَّةً مُسْلِمَةً لَكَ وَأَرِنَا مَنَاسِكَنَا وَتُبْ عَلَيْنَا ۖ إِنَّكَ أَنْتَ التَّوَّابُ الرَّحِيمُ",
            transliteration = "Rabbenâ vec’alnâ müslimeyni leke ve min zürriyetinâ ümmeten müslimeten leke ve erinâ menâsikenâ ve tüb’aleynâ inneke entettevvâbürrahıym.",
            turkishMeaning = "\"Ey Rabbimiz! Bizi sana boyun eğenlerden kıl, neslimizden de sana itaat eden bir ümmet çıkar, bize ibadet usullerimizi göster, tevbemizi kabul  et; zira, tevbeleri çokça kabul eden, çok merhametli olan ancak sensin.\"",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.2)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_5",
            title = "Bakara Sûresi: 201. Âyet",
            arabicText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            transliteration = "...Rabbenâ âtina fiyddünyâ haseneten ve fiyl’âhireti haseneten ve kınâ azâbennâr.",
            turkishMeaning = "\"…Ey Rabbimiz! Bize dünyada da iyilik ver, ahirette de iyilik ver. Bizi cehennem azabından koru!\"",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.2)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_6",
            title = "Bakara Sûresi: 250. Âyet",
            arabicText = "رَبَّنَا أَفْرِغْ عَلَيْنَا صَبْرًا وَثَبِّتْ أَقْدَامَنَا وَانْصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ",
            transliteration = "...Rabbenâ efrig aleynâ sabren ve sebbit ekdâmenâ vensurnâ alel kavmil kâfirîn.",
            turkishMeaning = "“...Ey Rabbimiz! Üzerimize sabır yağdır, ayaklarımızı sağlam bastır ve şu kâfir kavme karşı bize yardım et.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.3)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_7",
            title = "Bakara Sûresi: 286. Âyet",
            arabicText = "رَبَّنَا لَا تُؤَاخِذْنَا إِنْ نَسِينَا أَوْ أَخْطَأْنَا ۚ رَبَّنَا وَلَا تَحْمِلْ عَلَيْنَا إِصْرًا كَمَا حَمَلْتَهُ عَلَى الَّذِينَ مِنْ قَبْلِنَا ۚ رَبَّنَا وَلَا تُحَمِّلْنَا مَا لَا طَاقَةَ لَنَا بِهِ ۖ وَاعْفُ عَنَّا وَاغْفِرْ لَنَا وَارْحَمْنَا ۚ أَنْتَ مَوْلَانَا فَانْصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ",
            transliteration = "Rabbenâ lâ tü’âhıznâ in nesiynâ ev ahta’nâ, Rabbenâ ve lâ tahmil ‘aleynâ ısran kemâ hameltehu ‘alelleziyne min kablinâ, Rabbenâ ve lâ tühammilnâ mâ lâ tâkate lenâ bihî, va’fü ‘annâ vağfir lenâ, verhamnâ ente mevlânâ fansurnâ ‘alel kavmil kâfiriyn.",
            turkishMeaning = "\"...Rabbimiz! Unutursak veya hataya düşersek bizi sorumlu tutma.",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.3)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_8",
            title = "Âl-i İmrân Sûresi: 8. Âyet",
            arabicText = "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِنْ لَدُنْكَ رَحْمَةً ۚ إِنَّكَ أَنْتَ الْوَهَّابُ",
            transliteration = "Rabbenâ lâ tüzığ kulûbenâ ba’de iz hedeytenâ veheb lenâ min ledünke rahmeten, inneke entel vehhâb.",
            turkishMeaning = "“Rabbimiz! Bizi hidayete erdirdikten sonra kalplerimizi eğriltme.",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.4)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_9",
            title = "Ârâf Sûresi: 47. Âyet",
            arabicText = "رَبَّنَا لَا تَجْعَلْنَا مَعَ الْقَوْمِ الظَّالِمِينَ",
            transliteration = "...Rabbenâ lâ tec’alnâ ma’al kavmiz zâlimiyn.",
            turkishMeaning = "\"...Ey Rabbimiz! Bizi zalimler topluluğu ile beraber bulundurma!\"",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.4)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_10",
            title = "Ârâf Sûresi: 126. Âyet",
            arabicText = "رَبَّنَا أَفْرِغْ عَلَيْنَا صَبْرًا وَتَوَفَّنَا مُسْلِمِينَ",
            transliteration = "...Rabbenâ efriğ ‘aleynâ sabren ve teveffenâ müslimiyn.",
            turkishMeaning = "\"...Ey Rabbimiz! Üzerimize sabır yağdır ve müslüman olarak  bizim canımızı al.\"",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.4)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_11",
            title = "Ârâf Sûresi: 155 . Âyet",
            arabicText = "أَنْتَ وَلِيُّنَا فَاغْفِرْ لَنَا وَارْحَمْنَا ۖ وَأَنْتَ خَيْرُ الْغَافِرِينَ",
            transliteration = "...Ente veliyyunâ fagfir lenâ verhamnâ ve ente hayrul gâfirîn.",
            turkishMeaning = "“...Sen bizim sahibimizsin, bizi bağışla ve bize acı! Sen bağışlayanların en iyisisin!”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.5)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_12",
            title = "Ârâf Sûresi: 156 . Âyet",
            arabicText = "وَاكْتُبْ لَنَا فِي هَٰذِهِ الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ إِنَّا هُدْنَا إِلَيْكَ",
            transliteration = "Vektub lenâ fî hâzihid dunyâ haseneten ve fîl âhırati innâ hudnâ ileyk...",
            turkishMeaning = "“Bize, bu dünyada da iyilik yaz ahirette de. Şüphesiz biz sana döndük...”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.5)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_13",
            title = "Yûnus Sûresi: 85. Âyet",
            arabicText = "عَلَى اللَّهِ تَوَكَّلْنَا رَبَّنَا لَا تَجْعَلْنَا فِتْنَةً لِلْقَوْمِ الظَّالِمِينَ",
            transliteration = "Fe kâlû alâllâhi tevekkelnâ, rabbenâ lâ tec’alnâ fitneten lil kavmiz zâlimîn.",
            turkishMeaning = "\"Biz yalnız Allah’a tevekkül ettik. Ey Rabbimiz, bizi zalimler topluluğunun baskı ve şiddetine maruz bırakma!\"",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.5)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_14",
            title = "Hud Sûresi: 41. Âyet",
            arabicText = "بِسْمِ اللَّهِ مَجْرَاهَا وَمُرْسَاهَا ۚ إِنَّ رَبِّي لَغَفُورٌ رَحِيمٌ",
            transliteration = "...Bismillâhi mecrâhâ ve mursâhâ, inne rabbî le gafûrun rahîm.",
            turkishMeaning = "“...O’nun yürümesi ve durması Allah’ın adıyladır. Rabbim bağışlar ve merhamet eder.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.6)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_15",
            title = "Hud Sûresi: 47. Âyet",
            arabicText = "رَبِّ إِنِّي أَعُوذُ بِكَ أَنْ أَسْأَلَكَ مَا لَيْسَ لِي بِهِ عِلْمٌ ۖ وَإِلَّا تَغْفِرْ لِي وَتَرْحَمْنِي أَكُنْ مِنَ الْخَاسِرِينَ",
            transliteration = "Rabbi innî eûzu bike en es'eleke mâ leyse lî bihî ilm(ilmun), ve illâ tagfirlî ve terhamnî ekun minel hâsirîn.",
            turkishMeaning = "“...Rabbim! Şüphesiz ben senden hakkında bilgim olmayan şeyi istemekten sana sığınırım. Eğer beni bağışlamaz ve bana acımazsan, şüphesiz ziyanat uğrayanlardan olurum.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.6)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_16",
            title = "Hud Sûresi: 88. Âyet",
            arabicText = "وَمَا تَوْفِيقِي إِلَّا بِاللَّهِ ۚ عَلَيْهِ تَوَكَّلْتُ وَإِلَيْهِ أُنِيبُ",
            transliteration = "...Ve mâ tevfîkî illâ billâh(billâhi), aleyhi tevekkeltu ve ileyhi unîb.",
            turkishMeaning = "“...Başarım ancak Allah’ın yardımı iledir. Ben yalnızca O’na dayandım ve ancak O’na döneceğim”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.6)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_17",
            title = "Yusuf Sûresi: 101. Âyet",
            arabicText = "تَوَفَّنِي مُسْلِمًا وَأَلْحِقْنِي بِالصَّالِحِينَ",
            transliteration = "...Teveffenî muslimen ve elhıknî bis sâlihîn.",
            turkishMeaning = "“…(Ey Rabbim!) Beni müslüman olarak vefât ettir ve beni sâlihler arasına kat!”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.7)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_18",
            title = "İbrahim Sûresi: 40. Âyet",
            arabicText = "رَبِّ اجْعَلْنِي مُقِيمَ الصَّلَاةِ وَمِنْ ذُرِّيَّتِي ۚ رَبَّنَا وَتَقَبَّلْ دُعَاءِ",
            transliteration = "Rabbic’alnî mukîmes salâti ve min zurriyyetî rabbenâ ve tekabbel duâi.",
            turkishMeaning = "“Ey Rabbim! Beni ve soyumdan gelecekleri namazı devamlı kılanlardan eyle; ey Rabbimiz! Duamı kabul et!”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.7)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_19",
            title = "İbrahim Sûresi: 41. Âyet",
            arabicText = "رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ",
            transliteration = "Rabbenâgfirlî ve li vâlideyye ve lil mu’minîne yevme yekûmul hisâb.",
            turkishMeaning = "“Ey Rabbimiz! (Amellerin) hesap olunacağı gün beni, ana -babamı ve müminleri bağışla!”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.7)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_20",
            title = "İsrâ Sûresi: 24. Âyet",
            arabicText = "رَبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            transliteration = "...Rabbirhamhumâ kemâ rabbeyânî sagîrâ.",
            turkishMeaning = "“...Rabbim! Küçüklüğümde onlar beni nasıl yetiştirmişlerse, şimdi de sen onlara (öyle) rahmet et!”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.8)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_21",
            title = "İsrâ Sûresi: 80. Âyet",
            arabicText = "رَبِّ أَدْخِلْنِي مُدْخَلَ صِدْقٍ وَأَخْرِجْنِي مُخْرَجَ صِدْقٍ وَاجْعَلْ لِي مِنْ لَدُنْكَ سُلْطَانًا نَصِيرًا",
            transliteration = "...Rabbi edhılnî mudhale sıdkın ve ahricnî muhrace sıdkın vec’al lî min ledunke sultânen nasîrâ.",
            turkishMeaning = "“...Rabbim! Gireceğim yere dürüstlükle girmemi sağla; çıkacağım yerden de dürüstlükle çıkmamı sağla. Bana tarafından, hakkıyla yardım edici bir kuvvet ver.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.8)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_22",
            title = "Kehf Sûresi: 10. Âyet",
            arabicText = "رَبَّنَا آتِنَا مِنْ لَدُنْكَ رَحْمَةً وَهَيِّئْ لَنَا مِنْ أَمْرِنَا رَشَدًا",
            transliteration = "...Rabbenâ âtinâ min ledunke rahmeten ve heyyi' lenâ min emrinâ raşedâ.",
            turkishMeaning = "“...Ey Rabbimiz! Bize katından bir rahmet ver ve içinde bulunduğumuz şu durumda bize kurtuluş ve doğruluğa ulaşmayı kolaylaştır.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.8)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_23",
            title = "Kehf Sûresi: 24. Âyet",
            arabicText = "عَسَىٰ أَنْ يَهْدِيَنِ رَبِّي لِأَقْرَبَ مِنْ هَٰذَا رَشَدًا",
            transliteration = "...Asâ en yehdiyeni rabbî li akrabe min hâzâ raşedâ.",
            turkishMeaning = "“...Umarım Rabbim beni, bundan daha doğru olana ulaştırır.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.9)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_24",
            title = "Tâhâ Sûresi: 25-28. Âyetler",
            arabicText = "رَبِّ اشْرَحْ لِي صَدْرِي ۝ وَيَسِّرْ لِي أَمْرِي ۝ وَاحْلُلْ عُقْدَةً مِنْ لِسَانِي ۝ يَفْقَهُوا قَوْلِي",
            transliteration = "...Rabbişrah lî sadrî. Ve yessir lî emrî. Vahlul ukdeten min lisânî. Yefkahû kavlî.",
            turkishMeaning = "“...Rabbim! Gönlüme ferahlık ver. İşimi bana kolaylaştır. Dilimdeki tutukluğu çöz. Ki sözümü anlasınlar.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.9)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_25",
            title = "Tâhâ Sûresi: 114. Âyet",
            arabicText = "رَبِّ زِدْنِي عِلْمًا",
            transliteration = "...Rabbi zidnî ılmâ.",
            turkishMeaning = "“...Rabbim, ilmimi artır.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.9)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_26",
            title = "Enbiyâ Sûresi: 83. Âyet",
            arabicText = "أَنِّي مَسَّنِيَ الضُّرُّ وَأَنْتَ أَرْحَمُ الرَّاحِمِينَ",
            transliteration = "...Ennî messeniyed durru ve ente erhamur râhimîn.",
            turkishMeaning = "“...Başıma bu dert geldi. Sen, merhametlilerin en merhametlisisin.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.10)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_27",
            title = "Enbiyâ Sûresi: 89. Âyet",
            arabicText = "رَبِّ لَا تَذَرْنِي فَرْدًا وَأَنْتَ خَيْرُ الْوَارِثِينَ",
            transliteration = "...Rabbi lâ tezernî ferden ve ente hayrul vârisîn.",
            turkishMeaning = "“...Rabbim! Beni tek başıma bırakma. Sen varislerin en hayırlısısın.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.10)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_28",
            title = "Müminun Sûresi: 26. Âyet",
            arabicText = "رَبِّ انْصُرْنِي بِمَا كَذَّبُونِ",
            transliteration = "...Rabbinsurnî bimâ kezzebûni.",
            turkishMeaning = "“...Rabbim! Beni yalanlamalarına karşı bana yardım et!”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.10)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_29",
            title = "Müminun Sûresi: 29. Âyet",
            arabicText = "رَبِّ أَنْزِلْنِي مُنْزَلًا مُبَارَكًا وَأَنْتَ خَيْرُ الْمُنْزِلِينَ",
            transliteration = "...Rabbi enzilnî munzelen mubâraken ve ente hayrul munzilîn.",
            turkishMeaning = "“...Ey Rabbim! Beni bereketli bir yere kondur. Sen konuk edenlerin en hayırlısısın.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.11)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_30",
            title = "Müminun Sûresi: 97-98. Âyetler",
            arabicText = "رَبِّ أَعُوذُ بِكَ مِنْ هَمَزَاتِ الشَّيَاطِينِ ۝ وَأَعُوذُ بِكَ رَبِّ أَنْ يَحْضُرُونِ",
            transliteration = "...Rabbi eûzu bike min hemezâtiş şeyâtîn. Ve eûzu bike rabbi en yahdurûni.",
            turkishMeaning = "“...Ey Rabbim!  Şeytanların vesveselerinden sana sığınırım. Ey Rabbim!",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.11)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_31",
            title = "Müminun Sûresi: 109. Âyet",
            arabicText = "رَبَّنَا آمَنَّا فَاغْفِرْ لَنَا وَارْحَمْنَا وَأَنْتَ خَيْرُ الرَّاحِمِينَ",
            transliteration = "...Rabbenâ âmennâ fagfir lenâ verhamnâ ve ente hayrur râhımîn.",
            turkishMeaning = "“...Ey Rabbimiz! Biz inandık, bizi bağışla, bize merhamet et, sen merhamet edenlerin en hayırlısısın.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.11)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_32",
            title = "Furkan Sûresi: 65. Âyet",
            arabicText = "رَبَّنَا اصْرِفْ عَنَّا عَذَابَ جَهَنَّمَ ۖ إِنَّ عَذَابَهَا كَانَ غَرَامًا",
            transliteration = "..Rabbenâsrif annâ azâbe cehenneme inne azâbehâ kâne garâmâ.",
            turkishMeaning = "“...Ey Rabbimiz! Bizden cehennem azabını uzaklaştır, gerçekten onun azabı sürekli bir helaktir!”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.12)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_33",
            title = "Furkan Sûresi: 74. Âyet",
            arabicText = "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا",
            transliteration = "..Rabbenâ heb lenâ min ezvâcinâ ve zurriyyâtinâ kurrate a’yunin vec’alnâ lil muttakîne imâmâ.",
            turkishMeaning = "“...Rabbimiz! Bize gözümüzü aydınlatacak eşler ve zürriyetler bağışla ve bizi takvâ sahiplerine önder kıl!”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.12)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_34",
            title = "Âl-i İmran Suresi: 38. Ayet",
            arabicText = "رَبِّ هَبْ لِي مِنْ لَدُنْكَ ذُرِّيَّةً طَيِّبَةً ۖ إِنَّكَ سَمِيعُ الدُّعَاءِ",
            transliteration = "Hunâlike deâ zekeriyyâ rabbeh(rabbehu), kâle rabbi heblî min ledunke zurriyyeten tayyibeh(tayyibeten), inneke semîud duâ’(duâi).",
            turkishMeaning = "“Rabbim! Bana katından temiz bir nesil bahşet. Şüphesiz sen duayı hakkıyla işitensin.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.12)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_35",
            title = "Şuara Sûresi: 83-85. Âyetler",
            arabicText = "رَبِّ هَبْ لِي حُكْمًا وَأَلْحِقْنِي بِالصَّالِحِينَ",
            transliteration = "Rabbi heb lî hukmen ve elhıknî bis sâlihîn. Vec’al lî lisâne sıdkın fîl âhırîn. Vec’alnî min veraseti cennetin naîm.",
            turkishMeaning = "“Ey Rabbim! Bana bir hikmet bahşet ve beni salih kimseler arasına kat.",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.13)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_36",
            title = "Neml Sûresi: 19. Âyet",
            arabicText = "رَبِّ أَوْزِعْنِي أَنْ أَشْكُرَ نِعْمَتَكَ الَّتِي أَنْعَمْتَ عَلَيَّ وَعَلَىٰ وَالِدَيَّ وَأَنْ أَعْمَلَ صَالِحًا تَرْضَاهُ وَأَدْخِلْنِي بِرَحْمَتِكَ فِي عِبَادِكَ الصَّالِحِينَ",
            transliteration = "...Rabbi evzı’nî en eşkure ni’metekelletî en’amte aleyye ve alâ vâlideyye ve en a’mele salihan terdâhu ve edhılnî bi rahmetike fî ibâdikes sâlihîn.",
            turkishMeaning = "“...Ey Rabbim! Beni; bana ve ana -babama verdiğin nimetlere şükretmeye ve razı olacağın salih ameller işlemeye sevk et ve beni rahmetinle salih kullarının arasına kat!”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.13)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_37",
            title = "A’raf Suresi: 23. Ayet",
            arabicText = "رَبَّنَا ظَلَمْنَا أَنْفُسَنَا وَإِنْ لَمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ الْخَاسِرِينَ",
            transliteration = "...Rabbenâ zalemnâ enfusenâ ve in lem tagfirlenâ ve terhamnâ le nekûnenne minel hâsirîn(hâsirîne).",
            turkishMeaning = "“Ey Rabbimiz! Biz kendimize zulmettik, eğer bizi bağışlamaz ve bize acımazsan mutlaka ziyân edenlerden oluruz.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.14)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_38",
            title = "Kasas Sûresi: 16. Âyet",
            arabicText = "رَبِّ إِنِّي ظَلَمْتُ نَفْسِي فَاغْفِرْ لِي",
            transliteration = "...Rabbi innî zalemtu nefsî fagfirlî...",
            turkishMeaning = "“... Rabbim! Doğrusu kendime zulmettim (başıma iş açtım). Beni bağışla...”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.14)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_39",
            title = "Kasas Sûresi: 21. Âyet",
            arabicText = "رَبِّ نَجِّنِي مِنَ الْقَوْمِ الظَّالِمِينَ",
            transliteration = "...Rabbi neccinî minel kavmiz zâlimîn.",
            turkishMeaning = "“... Rabbim! Beni zalimler güruhundan kurtar.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.14)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_40",
            title = "Kasas Sûresi: 24. Âyet",
            arabicText = "رَبِّ إِنِّي لِمَا أَنْزَلْتَ إِلَيَّ مِنْ خَيْرٍ فَقِيرٌ",
            transliteration = "...Rabbi innî limâ enzelte ileyye min hayrin fakîr.",
            turkishMeaning = "“...Rabbim! Bana göndereceğin her hayra muhtacım.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.15)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_41",
            title = "Saffat Sûresi: 100. Âyet",
            arabicText = "رَبِّ هَبْ لِي مِنَ الصَّالِحِينَ",
            transliteration = "...Rabbi heb lî mines sâlihîn.",
            turkishMeaning = "“Ey Rabbim! Bana sâlihlerden (bir oğul) ihsan et!”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.15)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_42",
            title = "Zuhruf Sûresi: 13-14. Âyetler (Bir Araca/Binite Binince Okunacak Duâ)",
            arabicText = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ ۝ وَإِنَّا إِلَىٰ رَبِّنَا لَمُنْقَلِبُونَ",
            transliteration = "...Subhânellezî sahhara lenâ hâzâ ve mâ kunnâ lehu mukrinîn. Ve innâ ilâ rabbinâ le munkalibûn.",
            turkishMeaning = "“...Bunu hizmetimize veren Allah’ın şanı yücedir. Bunlara bizim gücümüz yetmezdi. Şüphesiz biz Rabbimize döneceğiz.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.15)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_43",
            title = "Mümin Sûresi: 7-8. Âyetler",
            arabicText = "رَبَّنَا وَسِعْتَ كُلَّ شَيْءٍ رَحْمَةً وَعِلْمًا فَاغْفِرْ لِلَّذِينَ تَابُوا وَاتَّبَعُوا سَبِيلَكَ وَقِهِمْ عَذَابَ الْجَحِيمِ",
            transliteration = "...Rabbenâ vesi’te kulle şey’in rahmeten ve ilmen fagfir lillezîne tâbû vettebeû sebîleke ve kıhim azâbel cahîm. Rabbenâ ve edhilhum cennâti adninilletî vaadtehum ve men salaha min âbâihim ve ezvâcihim ve zurriyyâtihim inneke entel azîzul hakîm.",
            turkishMeaning = "“... Ey Rabbimiz! Senin rahmet ve ilmin her şeyi kuşatmıştır. O halde tevbe eden ve senin yoluna gidenleri bağışla, onları cehennem azabından koru! Rabbimiz! Onları da, onların atalarından, zevcelerinden, nesillerinden iyi olanları da kendilerine vâdettiğin Adn cennetlerine koy. Şüphesiz azîz ve hakîm olan sensin!”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.16)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_44",
            title = "Ahkaf Sûresi: 15. Âyet",
            arabicText = "رَبِّ أَوْزِعْنِي أَنْ أَشْكُرَ نِعْمَتَكَ الَّتِي أَنْعَمْتَ عَلَيَّ وَعَلَىٰ وَالِدَيَّ وَأَنْ أَعْمَلَ صَالِحًا تَرْضَاهُ وَأَصْلِحْ لِي فِي ذُرِّيَّتِي ۖ إِنِّي تُبْتُ إِلَيْكَ وَإِنِّي مِنَ الْمُسْلِمِينَ",
            transliteration = "...Rabbi evzı’nî en eşkure ni’metekelletî en’amte aleyye ve alâ vâlideyye ve en a’mele sâlihan terdâhu ve aslıh lî fî zurriyyetî, innî tubtu ileyke ve innî minel muslimîn.",
            turkishMeaning = "“...Rabbim! Bana ve ana -babama verdiğin nimete şükretmemi ve razı olacağın yararlı iş yapmamı temin et. Benim için de zürriyetim için de iy iliği devam ettir. Ben sana döndüm. Ve elbette ki ben müslümanlardanım.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.16)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_45",
            title = "Haşr Sûresi: 10. Âyet",
            arabicText = "رَبَّنَا اغْفِرْ لَنَا وَلِإِخْوَانِنَا الَّذِينَ سَبَقُونَا بِالْإِيمَانِ وَلَا تَجْعَلْ فِي قُلُوبِنَا غِلًّا لِلَّذِينَ آمَنُوا رَبَّنَا إِنَّكَ رَءُوفٌ رَحِيمٌ",
            transliteration = "..Rabbenâgfir lenâ ve li ihvâninâllezîne sebekûnâ bil îmâni ve lâ tec’al fî kulûbinâ gıllen lillezîne âmenû rabbenâ inneke raûfun rahîm.",
            turkishMeaning = "“...Rabbimiz! Bizi ve bizden önce gelip geçmiş imanlı kardeşlerimizi bağışla; kalplerimizde, iman edenlere karşı hiçbir kin bırakma! Rabbimiz! Şüphesiz ki sen çok şefkatli, çok merhametlisin!”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.17)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_46",
            title = "Mümtehine Sûresi: 4-5. Âyetler",
            arabicText = "رَبَّنَا عَلَيْكَ تَوَكَّلْنَا وَإِلَيْكَ أَنَبْنَا وَإِلَيْكَ الْمَصِيرُ",
            transliteration = "..Rabbenâ aleyke tevekkelnâ ve ileyke enebnâ ve ileykel masîr. Rabbenâ lâ tec’alnâ fitneten lillezîne keferû, vagfir lenâ rabbenâ, inneke entel azîzul hakîm.",
            turkishMeaning = "“...Rabbimiz! Ancak sana dayandık, sana yöneldik. Dönüş de ancak sanadır. Rabbimiz! Bizi, inkâr edenler için deneme konusu kılma, bizi bağışla! Ey Rabbimiz! Yegâne galip ve hikmet sahibi, ancak sensin.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.17)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_47",
            title = "Tahrim Sûresi: 8. Âyet",
            arabicText = "رَبَّنَا أَتْمِمْ لَنَا نُورَنَا وَاغْفِرْ لَنَا ۖ إِنَّكَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
            transliteration = "...Rabbenâ etmim lenâ nûranâ vagfir lenâ, inneke alâ kulli şey'in kadîr.",
            turkishMeaning = "“...Ey Rabbimiz! Nûrumuzu bizim için tamamla, bizi bağışla; çünkü sen her şeye kadirsin.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.18)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_48",
            title = "Kalem Sûresi: 51-52. Âyetler (Nazar Duası)",
            arabicText = "وَإِنْ يَكَادُ الَّذِينَ كَفَرُوا لَيُزْلِقُونَكَ بِأَبْصَارِهِمْ لَمَّا سَمِعُوا الذِّكْرَ وَيَقُولُونَ إِنَّهُ لَمَجْنُونٌ ۝ وَمَا هُوَ إِلَّا ذِكْرٌ لِلْعَالَمِينَ",
            transliteration = "Ve in yekâdullezîne keferû le yuzlikûneke bi ebsârihim lemmâ semiûz zikra ve yekûlûne innehu le mecnûn. Ve mâ huve illâ zikrun lil âlemîn.",
            turkishMeaning = "“O inkâr edenler Zikr’i (Kur’an’ı) işittikleri zaman, neredeyse seni gözleriyle devirivereceklerdi. Hâla da (kin ve hasetlerinden:) «Hiç şüphe yok o bir delidir» derler. Oysa o (Kur’an), âlemler için ancak bir öğüttür.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.18)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_49",
            title = "Nuh Sûresi: 28. Âyet",
            arabicText = "رَبِّ اغْفِرْ لِي وَلِوَالِدَيَّ وَلِمَنْ دَخَلَ بَيْتِيَ مُؤْمِنًا وَلِلْمُؤْمِنِينَ وَالْمُؤْمِنَاتِ",
            transliteration = "Rabbigfirlî ve li vâlideyye ve li men dehale beytiye mu’minen ve lil mu’minîne vel mu’minât(mu’minâti) ve lâ tezidiz zâlimîne illâ tebârâ.",
            turkishMeaning = "“Rabbim! Beni, ana -babamı, iman etmiş olarak evime girenleri, iman eden erkekleri ve iman eden kadınları bağışla, zalimlerin de ancak helâkini arttır.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.19)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_50",
            title = "Şifa Âyetleri (Hastalara Okunacak Dualar)",
            arabicText = "وَيَشْفِ صُدُورَ قَوْمٍ مُؤْمِنِينَ ۝ وَشِفَاءٌ لِمَا فِي الصُّدُورِ ۝ وَنُنَزِّلُ مِنَ الْقُرْآنِ مَا هُوَ شِفَاءٌ وَرَحْمَةٌ لِلْمُؤْمِنِينَ",
            transliteration = "...Ve yeşfi sudûre kavmin mu'minîn.",
            turkishMeaning = "“Allah, mümin bir topluluğun kalplerine şifa versin/gönüllerini ferahlatsın!” (et-Tevbe, 14)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.20)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_51",
            title = "Dua #51",
            arabicText = "وَيَشْفِ صُدُورَ قَوْمٍ مُؤْمِنِينَ",
            transliteration = "...Ve şifâun limâ fîs sudûr...",
            turkishMeaning = "“…Gönüllerdeki dertlere şifâdır...” (Yûnus, 57)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.20)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_52",
            title = "Dua #52",
            arabicText = "وَشِفَاءٌ لِمَا فِي الصُّدُورِ",
            transliteration = "...Yahrucu min butûnihâ şarâbun muhtelifun elvânuhu fîhi şifâun lin nâs...",
            turkishMeaning = "“…Onların (arıların) karınlarından renkleri çeşitli bir şerbet (bal) çıkar ki, onda insanlar için şifâ vardır…” (en-Nahl, 69)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.20)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_53",
            title = "Dua #53",
            arabicText = "يَخْرُجُ مِنْ بُطُونِهَا شَرَابٌ مُخْتَلِفٌ أَلْوَانُهُ فِيهِ شِفَاءٌ لِلنَّاسِ",
            transliteration = "Ve nunezzilu minel kur’âni mâ huve şifâun ve rahmetun lil mu’minîn...",
            turkishMeaning = "“Biz, Kur’ân’dan öyle bir şey indiriyoruz ki o, mü’minler için şifâ ve rahmettir…” (el-İsrâ, 82)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.20)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_54",
            title = "Dua #54",
            arabicText = "وَنُنَزِّلُ مِنَ الْقُرْآنِ مَا هُوَ شِفَاءٌ وَرَحْمَةٌ لِلْمُؤْمِنِينَ",
            transliteration = "Ve izâ maridtu fe huve yeşfîn.",
            turkishMeaning = "“Hastalandığım zaman bana şifâ veren O’dur.” (eş-Şuarâ, 80)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.20)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_55",
            title = "Dua #55",
            arabicText = "وَإِذَا مَرِضْتُ فَهُوَ يَشْفِينِ",
            transliteration = "...Kul huve lillezîne âmenû huden ve şifâ'...",
            turkishMeaning = "“…De ki: O, (Kur’ân) inananlar için doğru yolu gösteren bir kılavuzdur ve şifâdır…” (Fussılet, 44)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.20)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_56",
            title = "Dua #56",
            arabicText = "قُلْ هُوَ لِلَّذِينَ آمَنُوا هُدًى وَشِفَاءٌ",
            transliteration = "...Rabbenâ zalemnâ enfusenâ ve in lem tagfirlenâ ve terhamnâ le nekûnenne minel hâsirîn(hâsirîne).",
            turkishMeaning = "“Ey Rabbimiz! Biz kendimize zulmettik, eğer bizi bağışlamaz ve bize acımazsan mutlaka ziyân edenlerden oluruz.” (A’raf Suresi, 23)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.21)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_57",
            title = "HZ. NUH’UN (A.S.) DUASI",
            arabicText = "رَبَّنَا ظَلَمْنَا أَنْفُسَنَا وَإِنْ لَمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ الْخَاسِرِينَ",
            transliteration = "...Rabbi innî eûzu bike en es’eleke mâ leyse lî bihî ilm(ilmun), ve illâ tagfirlî ve terhamnî ekun minel hâsirîn.",
            turkishMeaning = "“Rabbim! Şüphesiz ben senden hakkında bilgim olmayan şeyi istemekten sana sığınırım. Eğer beni bağışlamaz ve bana acımazsan, şüphesiz ziyana uğrayanlardan olurum.” (Hûd Suresi, 47)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.21)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_58",
            title = "HZ. İBRAHİM’İN (A.S.) DUALARI",
            arabicText = "رَبِّ إِنِّي أَعُوذُ بِكَ أَنْ أَسْأَلَكَ مَا لَيْسَ لِي بِهِ عِلْمٌ",
            transliteration = "Rabbenâ vec’alnâ müslimeyni leke ve min zürriyetinâ ümmeten müslimeten leke ve erinâ menâsikenâ ve tüb’aleynâ inneke entettevvâbürrahıym.",
            turkishMeaning = "“Rabbimiz! Bizi sana teslim olmuş kimseler kıl. Soyumuzdan da sana teslim olmuş bir ümmet kıl. Bize ibadet yerlerini ve ilkelerini göster. Tövbemizi kabul et. Çünkü sen, tövbeleri çok kabul edensin, çok merhametli olansın.” (Bakara Suresi, 128)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.22)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_59",
            title = "Dua #59",
            arabicText = "رَبَّنَا وَاجْعَلْنَا مُسْلِمَيْنِ لَكَ وَمِنْ ذُرِّيَّتِنَا أُمَّةً مُسْلِمَةً لَكَ",
            transliteration = "Rabbenâ veb’as fîhim resûlen minhum yetlû aleyhim âyâtike ve yuallimuhumul kitâbe vel hikmete ve yuzekkîhim inneke entel azîzul hakîm(hakîmu).",
            turkishMeaning = "“Rabbimiz! İçlerinden onlara bir Peygamber gönder; onlara âyetlerini okusun, kitabı ve hikmeti öğretsin ve onları her kötülükten arındırsın.",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.22)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_60",
            title = "Dua #60",
            arabicText = "رَبَّنَا وَابْعَثْ فِيهِمْ رَسُولًا مِنْهُمْ يَتْلُو عَلَيْهِمْ آيَاتِكَ",
            transliteration = "Rabbic’alnî mukîmes salâti ve min zurriyyetî rabbenâ ve tekabbel duâi.",
            turkishMeaning = "“Rabbim! Beni namaza devam eden bir kimse eyle. Soyumdan da böyle kimseler yarat. Rabbimiz! Duamı kabul eyle.” (İbrahim Suresi, 40)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.23)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_61",
            title = "Dua #61",
            arabicText = "رَبِّ اجْعَلْنِي مُقِيمَ الصَّلَاةِ وَمِنْ ذُرِّيَّتِي رَبَّنَا وَتَقَبَّلْ دُعَاءِ",
            transliteration = "Rabbenâgfirlî ve li vâlideyye ve lil mu’minîne yevme yekûmul hisâb.",
            turkishMeaning = "“Ey Rabbimiz! (Amellerin) hesap olunacağı gün, beni ana -babamı ve mü’minleri bağışla!” (İbrahim Suresi, 41)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.23)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_62",
            title = "Dua #62",
            arabicText = "رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ",
            transliteration = "Rabbi heb lî hukmen ve elhıknî bis sâlihîn. Vec’al lî lisâne sıdkın fîl âhırîn. Vec’alnî min veraseti cennetin naîm.",
            turkishMeaning = "“Ey Rabbim! Bana bir hikmet bahşet ve beni salih kimseler arasına kat.",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.23)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_63",
            title = "Dua #63",
            arabicText = "رَبِّ هَبْ لِي حُكْمًا وَأَلْحِقْنِي بِالصَّالِحِينَ",
            transliteration = "..Rabbenâ aleyke tevekkelnâ ve ileyke enebnâ ve ileykel masîr. Rabbenâ lâ tec’alnâ fitneten lillezîne keferû, vagfir lenâ rabbenâ, inneke entel azîzul hakîm.",
            turkishMeaning = "“…Rabbimiz! Ancak sana dayandık, sana yöneldik. Dönüş de ancak sanadır. Rabbimiz! Bizi, inkâr edenler için deneme konusu kılma, bizi bağışla!",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.24)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_64",
            title = "HZ. EYÜP’ÜN (A.S.) DUASI",
            arabicText = "رَبَّنَا عَلَيْكَ تَوَكَّلْنَا وَإِلَيْكَ أَنَبْنَا وَإِلَيْكَ الْمَصِيرُ",
            transliteration = "…Ennî messeniyed durru ve ente erhamur râhimîn.",
            turkishMeaning = "“…Başıma bu dert geldi. Sen, merhametlilerin en merhametlisisin.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.24)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_65",
            title = "HZ. MUSA’NIN (A.S.) DUASI",
            arabicText = "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي",
            transliteration = "…Rabbişrah lî sadrî. Ve yessir lî emrî. Vahlul ukdeten min lisânî. Yefkahû kavlî.",
            turkishMeaning = "“…Rabbim! Gönlüme ferahlık ver. İşimi bana kolaylaştır. Dilimdeki tutukluğu çöz. Ki sözümü anlasınlar.” (Tâha Suresi, 25-28)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.25)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_66",
            title = "HZ. SÜLEYMAN’IN (A.S.) DUASI",
            arabicText = "رَبِّ أَوْزِعْنِي أَنْ أَشْكُرَ نِعْمَتَكَ الَّتِي أَنْعَمْتَ عَلَيَّ وَعَلَىٰ وَالِدَيَّ",
            transliteration = "…Rabbi evzı’nî en eşkure ni’metekelletî en’amte aleyye ve alâ vâlideyye ve en a’mele salihan terdâhu ve edhılnî bi rahmetike fî ibâdikes sâlihîn.",
            turkishMeaning = "“…Ey Rabbim! Beni; bana ve ana -babama verdiğin nimetlere şükretmeye ve razı olacağın salih ameller işlemeye sevk et ve beni rahmetinle salih kullarının arasına kat!” (Neml Suresi, 19)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.25)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_67",
            title = "HZ. YUNUS’UN (A.S.) DUASI",
            arabicText = "لَا إِلَٰهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
            transliteration = "Ve zennûni iz zehebe mugâdıben fe zanne en len nakdire aleyhi fe nâdâ fiz zulumâti en lâ ilâhe illâ ente subhâneke innî kuntu minez zâlimîn(zâlimîne).",
            turkishMeaning = "“Zünnûn'u da hatırla. Hani öfkelenerek (halkından ayrılıp) gitmişti de kendisini asla sıkıştırmayacağımızı sanmıştı. Derken karanlıklar içinde, \"Senden başka hiçbir ilah yoktur. Seni eksikliklerden uzak tutarım. Ben gerçekten (nefsine) zulmedenlerden oldum\" diye dua etti.” (Enbiya Suresi, 87)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.26)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_68",
            title = "HZ. ZEKERİYA’NIN (A.S.) DUASI",
            arabicText = "رَبِّ هَبْ لِي مِنْ لَدُنْكَ ذُرِّيَّةً طَيِّبَةً إِنَّكَ سَمِيعُ الدُّعَاءِ",
            transliteration = "Hunâlike deâ zekeriyyâ rabbeh(rabbehu), kâle rabbi heblî min ledunke zurriyyeten tayyibeh(tayyibeten), inneke semîud duâ’(duâi).",
            turkishMeaning = "“Rabbim! Bana katından temiz bir nesil bahşet. Şüphesiz sen duayı hakkıyla işitensin.” (Âl-i İmran Suresi, 38)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.26)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_69",
            title = "Dua #69",
            arabicText = "رَبِّ لَا تَذَرْنِي فَرْدًا وَأَنْتَ خَيْرُ الْوَارِثِينَ",
            transliteration = "…Rabbi lâ tezernî ferden ve ente hayrul vârisîn.",
            turkishMeaning = "“…Rabbim! Beni tek başıma bırakma. Sen varislerin en hayırlısısın.”",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.27)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_70",
            title = "PEYGAMBER EFENDİMİZ’İN DUALARI",
            arabicText = "اللَّهُمَّ مَالِكَ الْمُلْكِ تُؤْتِي الْمُلْكَ مَنْ تَشَاءُ",
            transliteration = "…Rabbi edhılnî mudhale sıdkın ve ahricnî muhrace sıdkın vec’al lî min ledunke sultânen nasîrâ.",
            turkishMeaning = "“…Rabbim! Gireceğim yere dürüstlükle girmemi sağla; çıkacağım yerden de dürüstlükle çıkmamı sağla. Bana tarafından, hakkıyla yardım edici bir kuvvet ver.” (İsra Suresi, 80)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.27)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_71",
            title = "Dua #71",
            arabicText = "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ",
            transliteration = "...Allâhumme mâlikel mulki tû’til mulke men teşâu ve tenziul mulke mimmen teşâ’(teşâu), ve tuizzu men teşâu ve tuzillu men teşâ’(teşâu, bi yedikel hayr(hayru), inneke alâ kulli şey’in kadîr(kadîrun). Tûlicul leyle fîn nehâri ve tûlicun nehâra fîl leyl(leyli), ve tuhricul hayya minel meyyiti ve tuhricul meyyite minel hayy(hayyi), ve terzuku men teşâu bi gayri hısâb(hısâbın).",
            turkishMeaning = "“Ey mülkün sahibi olan Allah’ım! Sen mülkü dilediğine verirsin.",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.28)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_72",
            title = "Dua #72",
            arabicText = "اللَّهُمَّ اهْدِنِي وَسَدِّدْنِي",
            transliteration = "Allahümme einnî ala zikrike ve şükrike ve hüsni ibadetik",
            turkishMeaning = "“Allah’ım! Seni zikretmek, nimetlerine şükretmek ve sana en güzel biçimde ibadet etmek konusunda bana yardım et.”  (İbn Huzeyme, Dua, No:751; Hâkim, No: 1838, I, 499)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.29)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_73",
            title = "Dua #73",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ رَحْمَةً مِنْ عِنْدِكَ تَهْدِي بِهَا قَلْبِي",
            transliteration = "Allahümme inni es'elükel hüda vessedede",
            turkishMeaning = "“Allahım! Senden beni doğru yola iletmeni ve o yolda başarılı kılmanı niyâz ederim.” (Müslim, Zikir 78)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.29)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_74",
            title = "Dua #74",
            arabicText = "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ",
            transliteration = "Allahümme innî es’elüke rahmeten min indike tehdi bihâ kalbi ve tecmau bihâ emri ve telümmü bihâ şa’sî ve tuslihu bihâ gâibî ve terfeu bihâ şâhidî ve tüzekki bihâ amelî ve tülhimünî bihâ rüşdî ve terüddü bihâ halfetî ve ta’sımunî bihâ min külli sûin.",
            turkishMeaning = "“Allâh’ım! Sen’den, katından verece ğin öyle bir rahmet istiyorum ki, onunla kalbime hidâyet, işlerime nizâm, dağınıklığıma tertip, içime kâmil îman,",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.30)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_75",
            title = "Dua #75",
            arabicText = "اللَّهُمَّ مُصَرِّفَ الْقُلُوبِ صَرِّفْ قُلُوبَنَا عَلَى طَاعَتِكَ",
            transliteration = "Yâ Mukallibel Kulûbi Sebbit Kalbî 'Alâ Dînik(e)",
            turkishMeaning = "“Ey kalpleri hâlden hâle çeviren Allâh’ım! Benim kalbimi dîninde sâbit kıl!” (Tirmizî, Kader 7, Daavât 90, 124)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.31)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_76",
            title = "Dua #76",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى",
            transliteration = "Allahümme ya musarrifel-kulubi sarrif kulubena ala taatike",
            turkishMeaning = "“Ey kalpleri yönlendiren Allahım! Kalplerimizi sana itaate yönelt!” (Müslim, Kader 17)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.31)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_77",
            title = "Dua #77",
            arabicText = "اللَّهُمَّ رَبَّ هَٰذِهِ الدَّعْوَةِ التَّامَّةِ وَالصَّلَاةِ الْقَائِمَةِ آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ",
            transliteration = "Allahümme innî es'elükel-hüdâ ve't-tüka ve'l-'afafe ve'l-ğınâ",
            turkishMeaning = "“Allahım! Senden hidâyet, takvâ, iffet ve gönül zenginliği isterim.” (Müslim, Zikir 72)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.32)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_78",
            title = "Kim ezanı işittiği zaman:",
            arabicText = "اللَّهُمَّ اجْعَلْ فِي قَلْبِي نُورًا وَفِي بَصَرِي نُورًا وَفِي سَمْعِي نُورًا",
            transliteration = "Allahumme Rabbe hezihi’d-da’veti’t-tâmme. Vesselatil kâimeti âti Muhammedenil vesilete vel fazîlete vebashu makâmen Mahmudenillezi veadteh.",
            turkishMeaning = "“-Ey bu eksiksiz dâvetin ve kılınan namazın Rabbi! Hazret -i Muhammed -aleyhissalâtü vesselâm -’a Vesîle’yi ve fazîleti ver. O’nu va’dettiğin Makâm -ı Mahmûd’a ulaştır! derse, ona kıyâmet günü mutlakâ şefaat ederim.”  (Buhârî, Ezân, 8; Ebû Dâvûd, Salât, 37/529)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.32)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_79",
            title = "Nebî -sallâllâhu aleyhi ve sellem- Efendimiz şöyle dua etmişlerdir:",
            arabicText = "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ",
            transliteration = "Allâhümmec’al fî kalbî nûrâ ve fî basarî nûrâ, ve fî sem’î nûrâ ve ‘an yemînî nûrâ ve ‘an yesârî nûrâ ve fevkî nûrâ ve tahtî nûrâ ve emâmî nûrâ ve halfî nûrâ, vec’allî nûrâ.",
            turkishMeaning = "“Allah’ım! Kalbime büyük bir nûr ver; gözüme bir nûr, kulağıma bir nûr ver; sağıma bir nûr, soluma bir nûr ver; üstüme bir nûr, altıma bir nûr ver; önüme bir nûr, arkama bir nûr ver; bana büyük bir nûr ihsân eyle!”  (Buhârî, Deavât, 9; Müslim, Müsâfirîn, 181)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.33)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_80",
            title = "Helal Rızık için Dua Rasûlullah -sallâllâhu aleyhi ve sellem- Efendimiz şöyle dua etmişlerdir:",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ حُبَّكَ وَحُبَّ مَنْ يُحِبُّكَ",
            transliteration = "Allâhümmekfinî bihelâlike an harâmik, ve ağninî bifazlike ammen sivâk.",
            turkishMeaning = "“Allahım! Bana helâl rızık nasib ederek haramlardan koru! Lütfunla beni senden başkasına muhtaç etme!” (Tirmizî, Daavât 111)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.33)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_81",
            title = "Dua #81",
            arabicText = "اللَّهُمَّ اغْفِرْ لِي وَارْحَمْنِي وَاهْدِنِي وَعَافِنِي وَارْزُقْنِي",
            transliteration = "Allahümme innî es'eluke hubbeke ve hubbe men yuhibbuke ve'l-amele’l-lezi yübelliğuni hubbeke. Allahummec'al hubbeke ehabbe ileyye min nefsî ve ehlî ve mine'l- mâil bârid.",
            turkishMeaning = "“Allahım! Senden seni sevmeyi, seni sevenleri sevmeyi ve senin sevgine ulaştıracak amelleri sevmeyi dilerim. Allahım! Senin sevgini bana canımdan, ailemden ve soğuk sudan daha ileri kıl!” (Tirmizî, Daavât 73)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.34)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_82",
            title = "Dua #82",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ خَيْرِ مَا سَأَلَكَ نَبِيُّكَ مُحَمَّدٌ ﷺ",
            transliteration = "Allahummağfirli verhamni vehdini ve afıni verzukni",
            turkishMeaning = "“Allahım, beni bağışla, bana merhamet et, rızânı kazandıracak işler yaptır, bana âfiyet ve hayırlı rızık ver.” (Müslim, Zikir 35)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.34)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_83",
            title = "– “O duaların hepsini içine alan bir duayı size öğreteyim mi? Şöyle deyiniz:",
            arabicText = "اللَّهُمَّ فَأَيُّمَا مُؤْمِنٍ سَبَبْتُهُ فَاجْعَلْ ذَٰلِكَ لَهُ قُرْبَةً إِلَيْكَ يَوْمَ الْقِيَامَةِ",
            transliteration = "Allâhümme innî es’elüke min hayri mâ seeleke minhü nebiyyüke Muhammedün sallallahu aleyhi ve sellem. Ve neûzü bike min şerri mesteâzeke minhü nebiyyüke Muhammedün sallallahu aleyhi ve sellem. Ve ente’l–müsteân, ve aleyke’l–belâğ, ve lâ havle velâ kuvvete illâ billâh",
            turkishMeaning = "“Allahım! Peygamber’in Muhammed sallallahu aleyhi ve sellem’in senden dilediği hayırları ben de dilerim. Peygamber’i n Muhammed sallallahu aleyhi ve sellem’in sana sığındığı şerlerden biz de sana sığınırız. Yardım ancak senden beklenir. İnsanı dünya ve âhirette muradına ulaştıracak sensin.",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.35)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_84",
            title = "Kul Hakkı için Dua Nebî -sallâllâhu aleyhi ve sellem- Efendimiz şöyle dua etmişlerdir:",
            arabicText = "اللَّهُمَّ إِنِّي ظَلَمْتُ نَفْسِي ظُلْمًا كَثِيرًا وَلَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            transliteration = "Allahümme Fe eyyüme mü'minin sebebtühü fecal zelike lehü gurbeten ileyke yevme'l kıyameti",
            turkishMeaning = "“Yâ Rabb! Ben hangi bir mü’mine onu üzecek ve gönlüne ağır gelecek bir söz söylemişsem kıyamet gününde o sözü onun için Sana kurbiyyet eyle; yani o sözden müteessir olduğu kadar onu sana yaklaştır.” (Buhârî, Deavât, 34)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.36)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_85",
            title = "Dua #85",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْعَجْزِ وَالْكَسَلِ وَالْجُبْنِ وَالْبُخْلِ وَعَذَابِ الْقَبْرِ",
            transliteration = "",
            turkishMeaning = "“Allahım! Ben kendime çok zulmettim. Günahları bağışlayacak ise yalnız sensin. Öyleyse tükenmez lutfunla beni bağışla, bana merhamet et.",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.36)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_86",
            title = "Dua #86",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ شَرِّ مَا عَمِلْتُ وَمِنْ شَرِّ مَا لَمْ أَعْمَلْ",
            transliteration = "Allâhümme innî eûzü bike mine’l-aczi ve’l-keseli ve’l-cübni ve’l-heremi ve’l-buhli ve eûzü bike min azâbi’l-kabri. Ve eûzü bike min fitnetil mehya vel'memeti",
            turkishMeaning = "“Allahım! Âcizlikten, tembellikten, korkaklıktan, ihtiyarlayıp ele avuca düşmekten ve cimrilikten sana sığınırım. Kabir azâbından sana sığınırım. Hayat ve ölüm fitnesinden sana sığınırım.” (Müslim, Zikir 50)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.37)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_87",
            title = "Dua #87",
            arabicText = "اللَّهُمَّ أَصْلِحْ لِي دِينِي الَّذِي هُوَ عِصْمَةُ أَمْرِي وَأَصْلِحْ لِي دُنْيَايَ",
            transliteration = "",
            turkishMeaning = "“Allahım! Şimdiye kadar yaptığım, bundan sonra yapacağım işlerin şerrinden sana sığınırım.” (Müslim, Zikir 65, 66)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.37)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_88",
            title = "Dua #88",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ فِتْنَةِ النَّارِ وَعَذَابِ النَّارِ وَمِنْ شَرِّ الْغِنَى وَالْفَقْرِ",
            transliteration = "",
            turkishMeaning = "“Allahım! Bütün işlerimin başı olan dinim konusunda hataya düşmekten beni koru! Yaşadığım şu dünyadaki işlerimin yolunda gitmesini sağla! Dönüp varacağım âhiretimi kazanmama yardım et! Hayatım boyunca daha çok hayır yapmama imkân ver! Her türlü kötülükten kurtulmamı sağlayacak bir ölüm nasip et!” (Müslim, Zikir 71)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.38)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_89",
            title = "Dua #89",
            arabicText = "اللَّهُمَّ قَنِّعْنِي بِمَا رَزَقْتَنِي وَبَارِكْ لِي فِيهِ",
            transliteration = "",
            turkishMeaning = "“Allahım! Cehennem fitnesinden, cehennem azâbından, zenginliğin ve fakirliğin şerrinden sana sığınırım.” (Ebû Dâvûd, Vitir 32; Tirmizî, Daavât 77)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.38)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_90",
            title = "Dua #90",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ زَوَالِ نِعْمَتِكَ وَتَحَوُّلِ عَافِيَتِكَ",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Bana verdiğin rızık konusunda beni kanaat sahibi yap ve o rızkımı bereketli kıl. Zayi olan her nimetin daha hayırlısını bana ihsan eyle.” (Hâkim, De’avât, No:1878)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.39)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_91",
            title = "Nimetler için Dua Allah Rasûlü -sallâllâhu aleyhi ve sellem- Efendimiz şöyle dua etmişlerdir:",
            arabicText = "اللَّهُمَّ اغْفِرْ لِي خَطِيئَتِي وَجَهْلِي وَإِسْرَافِي فِي أَمْرِي",
            transliteration = "",
            turkishMeaning = "“Allahım! Verdiğin nimetin yok olup gitmesinden, lutfettiğin âfiyetin bozulmasından, ansızın vereceğin cezâdan ve senin gazabını üzerime çekecek her şeyden sana sığınırım” (Müslim, Zikir 96)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.39)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_92",
            title = "Dua #92",
            arabicText = "اللَّهُمَّ آتِ نَفْسِي تَقْوَاهَا وَزَكِّهَا أَنْتَ خَيْرُ مَنْ زَكَّاهَا",
            transliteration = "",
            turkishMeaning = "“Allahım! Günahlarımı, bilgisizlik yüzünden yaptıklarımı, haddimi aşarak işlediğim kusurlarımı, benden daha iyi bildiğin bütün suçlarımı bağışla!",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.40)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_93",
            title = "Dua #93",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ عِلْمٍ لَا يَنْفَعُ وَمِنْ قَلْبٍ لَا يَخْشَعُ",
            transliteration = "",
            turkishMeaning = "“Allahım! Âcizlikten, tembellikten, cimrilikten, ihtiyarlayıp ele avuca düşmekten ve kabir azâbından sana sığınırım. Allahım! Nefsime takvâ nasip et ve onu her türlü günahtan temizle; onu en iyi temizleyece k sensin. Ona yardım edip eğitecek sadece sensin.” (Müslim, Zikir 73)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.41)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_94",
            title = "Dua #94",
            arabicText = "اللَّهُمَّ لَكَ أَسْلَمْتُ وَبِكَ آمَنْتُ وَعَلَيْكَ تَوَكَّلْتُ",
            transliteration = "",
            turkishMeaning = "“Allahım! Faydasız ilimden, ürpermeyen gönülden, doyma bilmeyen nefisten ve kabul olunmayan duadan sana sığınırım.” (Müslim, Zikir 73)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.41)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_95",
            title = "Dua #95",
            arabicText = "اللَّهُمَّ حَسَّنْتَ خَلْقِي فَحَسِّنْ خُلُقِي",
            transliteration = "",
            turkishMeaning = "“Allahım! Sana teslim oldum, sana inandım, sana güvendim. Yüzümü, gönlümü sana çevirdim, senin yardımınla düşmanlara karşı mücâdele ettim.",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.42)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_96",
            title = "Dua #96",
            arabicText = "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Yaratılışımı güzel yaptın, ahlâkımı da güzelleştir.”  (İbn Hıbbân, Ed’ıye, No: 959)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.42)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_97",
            title = "Dua #97",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ مُنْكَرَاتِ الْأَخْلَاقِ وَالْأَعْمَالِ وَالْأَهْوَاءِ",
            transliteration = "",
            turkishMeaning = "“Allah’tan başka hiçbir ilâh yoktur, sâdece O vardır. O tektir ve şerîki (ortağı) yoktur. Mülk O’nundur, hamd de  O’na mahsustur. O, her şeye kâdirdir/her şeye gücü yeter. Allah’ım! Sen’in verdiğine mâni olacak yoktur, Sen’in menettiğini de verecek yoktur. Servet sâhiplerine Sen’in katında malları fayda vermez. (Ancak amel -i sâlihlerinden fayda görürler.)”  (Buhârî, E zân, 155, Deavât, 18; Müslim, Salât, 193)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.43)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_98",
            title = "Dua #98",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ شَرِّ سَمْعِي وَمِنْ شَرِّ بَصَرِي وَمِنْ شَرِّ لِسَانِي",
            transliteration = "",
            turkishMeaning = "“Allahım! Kötü ahlâklı olmaktan, fena işler yapmaktan ve yanlış inançlara sapmaktan sana sığınırım.” (Tirmizî, Daavât 126)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.43)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_99",
            title = "Dua #99",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ مُوجِبَاتِ رَحْمَتِكَ وَعَزَائِمَ مَغْفِرَتِكَ",
            transliteration = "",
            turkishMeaning = "“Allahım! Kulağımın şerrinden, gözümün şerrinden, dilimin şerrinden, kalbimin şerrinden ve cinsel organımın şerrinden sana sığınırım.”  (Ebû Dâvûd, Vitir 32; Tirmizî, Daavât 74)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.44)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_100",
            title = "Dua #100",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْبَرَصِ وَالْجُنُونِ وَالْجُذَامِ",
            transliteration = "",
            turkishMeaning = "“Allahım! Senin rahmetini kazandıracak, bağışlamanı sağlayacak işler yapmayı, her türlü günahtan uzak durmayı, bütün iyilikleri işlemeyi, cennete kavuşup cehennemden kurtulmayı nasip etmeni niyâz ediyorum.”  (Hâkim, el – Müstedrek, I, 525. Ayrıca bk. Tirmizî, Vitir 17)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.44)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_101",
            title = "Dua #101",
            arabicText = "اللَّهُمَّ فَالِقَ الْإِصْبَاحِ وَجَاعِلَ اللَّيْلِ سَكَنًا اقْضِ عَنِّي الدَّيْنَ وَأَغْنِنِي مِنَ الْفَقْرِ",
            transliteration = "",
            turkishMeaning = "“Allahım! Alaca hastalığından, akıl rahatsızlığından, cüzzâm illetinden ve kötü hastalıklardan sana sığınırım.” (Ebû Dâvûd, Vitir 32)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.45)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_102",
            title = "Borçları Ödemek için Dua Nebî -sallâllâhu aleyhi ve sellem- Efendimiz şöyle dua etmişlerdir:",
            arabicText = "اللَّهُمَّ أَلْهِمْنِي رُشْدِي وَأَعِذْنِي مِنْ شَرِّ نَفْسِي",
            transliteration = "",
            turkishMeaning = "“Sabahın aydınlığını var eden, geceyi dinlenme vakti yapan, güneşi ve ayı hesap vasıtası yapan Allah’ım! Bana borçlarımı ödemeyi ihsan eyle, benden fakirliği gider, kulağımı, gözümü ve kuvvetimi Senin yolunda kullanmayı nasip eyle.” (Malik, Dua, No: 495)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.45)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_103",
            title = "Dua #103",
            arabicText = "اللَّهُمَّ اغْسِلْ خَطَايَايَ بِمَاءِ الثَّلْجِ وَالْبَرَدِ",
            transliteration = "",
            turkishMeaning = "“Allahım! Beni senin doğru yoluna ilet! Nefsimin şerrinden beni koru!” (Tirmizî, Daavât 111)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.46)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_104",
            title = "Hatalar için Dua Allah Rasûlü -sallâllâhu aleyhi ve sellem- Efendimiz şöyle dua etmişlerdir:",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ صِحَّةً فِي إِيمَانٍ وَإِيمَانًا فِي حُسْنِ خُلُقٍ",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Hatalarımı kar ve soğuk su ile temizle, kalbimi hatalardan beyaz elbiseleri kirlerden temizlediğin gibi temizle, benimle günahlarımın arasını doğu ile batı arası kadar uzaklaştır.”  (Buhârî, De’avât, 38, 43 –45; Müslim, Dua, 49; Tirmizî, De’avât, 77)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.46)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_105",
            title = "Dua #105",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْجُوعِ فَإِنَّهُ بِئْسَ الضَّجِيعُ",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Senden iman içinde sağlık, güzel ahlâk içinde iman, peşinden rahmet, âfiyet, mağfiret ve rıza gelen bir kurtuluş istiyorum.”  (Hâkim, De’avât, No:",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.47)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_106",
            title = "Açlıktan Sığınma Dua Rasûlullah -sallâllâhu aleyhi ve sellem- Efendimiz şöyle dua etmişlerdir:",
            arabicText = "اللَّهُمَّ جَنِّبْنِي مُنْكَرَاتِ الْأَخْلَاقِ وَالْأَهْوَاءِ",
            transliteration = "",
            turkishMeaning = "“Allahım! Açlıktan sana sığınırım; o insanı avucunun içine alan ne fena bir haldir. Emanete ihânetten de sana sığınırım; o ne kötü bir huy ve tabiattır.” (Ebû Dâvûd, Vitir 32)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.47)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_107",
            title = "Dua #107",
            arabicText = "اللَّهُمَّ اغْفِرْ لِي جِدِّي وَهَزْلِي وَخَطَئِي وَعَمْدِي",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Kötü ahlâktan, nefsânî arzulardan, kötü işlerden ve ayıp şeylerden beni uzaklaştır.” (İbn Hıbbân, Ed’ıye, No: 960)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.48)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_108",
            title = "Mağfiret Duası Nebî -sallâllâhu aleyhi ve sellem- Efendimiz şöyle dua etmişlerdir:",
            arabicText = "اللَّهُمَّ آتِ نَفْسِي تَقْوَاهَا",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Benim hatâlarımı, cehâletle yaptıklarımı, işlerimde haddi aşmamı ve benden daha iyi bildiğin kusurlarımı mağfiret eyle! Allah’ım benim lâtîfelerimi, ciddiyetimi, hatâen yaptıklarımı ve kasten yaptıklarımı mağfiret eyle! Bütün bu kusurların bende bulunduğunu itiraf ederim.”  (Buhârî, Deavât, 60; Müslim, 70)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.48)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_109",
            title = "Dua #109",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْبُخْلِ وَأَعُوذُ بِكَ مِنَ الْجُبْنِ",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Nefsime takvasını ver ve nefsimi (her türlü kötü şeylerden)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.49)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_110",
            title = "Dua #110",
            arabicText = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ خَلَقْتَنِي وَأَنَا عَبْدُكَ",
            transliteration = "",
            turkishMeaning = "“Allahım! Cimrilikten sana sığınırım. Korkaklıktan sana sığınırım. Erzel -i ömre bırakılmaktan sana sığınırım, dünyâ fitnesinden: Yani Deccal fitnesinden sana sığınırım, kabir azâbından sana sığınırım.” (Buhârî, Tefsîr, Sûre: 16)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.49)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_111",
            title = "İstiğfârın en üstünü kulun şöyle demesidir:",
            arabicText = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ عَلَيْكَ تَوَكَّلْتُ وَأَنْتَ رَبُّ الْعَرْشِ الْعَظِيمِ",
            transliteration = "",
            turkishMeaning = "“«Allah’ım! Sen benim Rabbimsin. Sen’den başka ibâdete lâyık ilâh yoktur. Beni Sen yarattın. Ben Sen’in kulunum. Ezelde Sana verdiğim sözümde ve vaadimde hâlâ gücüm yettiğince durmaktayım. İşlediğim kusurların şerrinden Sana sığınırım. Bana lutfettiğin nîmetleri yüce huzûrunda minnetle anar, günâhımı îtirâf ederim. Beni affet, şüphe yok ki günahları Sen’den başka affedecek yoktur.»” (Buhârî, Deavât, 2, 16; Ebû Dâvûd, Edeb, 100-101)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.50)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_112",
            title = "Dua #112",
            arabicText = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            transliteration = "",
            turkishMeaning = "“Senin isminle ölür, Senin isminle dirilirim ey Allah’ım!”  (Buhârî, Deavât, 8; Müslim, Zikir, 59)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.50)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_113",
            title = "Dua #113",
            arabicText = "اللَّهُمَّ أَحْسِنْ عَاقِبَتَنَا فِي الْأُمُورِ كُلِّهَا وَأَجِرْنَا مِنْ خِزْيِ الدُّنْيَا وَعَذَابِ الْآخِرَةِ",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Bütün işlerimin sonucunu güzel eyle, beni dünyada rezil olmaktan ve ahiret azabından koru.”  (İbn Hıbbân, Ed’ıye, No: 949; el -Heysemî, Ed’ıye, 33, No: 17390)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.51)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_114",
            title = "Kim uyku arasında uyandığında:",
            arabicText = "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ سُبْحَانَ اللَّهِ وَالْحَمْدُ لِلَّهِ",
            transliteration = "",
            turkishMeaning = "“«Allah’tan başka ilâh yok, yalnız O vardır. Şerîki yoktur. Mülk O’nundur. Hamd de O’na mahsustur ve O, her şeye kâdirdir. Allah’a hamdeder, Allah’ı tesbîh ederim. Allah’tan başka ilâh yok ve Allah en büyüktür, Allah’a dayanmaktan başka kuvvet, kudret yoktur.»  dedikten sonra; «Ey Rabbim beni mağfiret et» der veya duâ ederse icabet olunur; bir de abdest alırsa namazı kabul olunur.” (Buhârî, Teheccüd, 21)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.51)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_115",
            title = "Dua #115",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ فِعْلَ الْخَيْرَاتِ وَتَرْكَ الْمُنْكَرَاتِ وَحُبَّ الْمَسَاكِينِ",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Senden hayırlı olan işleri yapmayı, aklın ve dinin çirkin gördüğü şeyleri terk etmeyi ve fakirlerin sevgisini istiyorum.” (Mâlik, Dua, No:508)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.52)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_116",
            title = "Mağfiret için Dua Rasûlullah -sallâllâhu aleyhi ve sellem- Efendimiz şöyle dua etmişlerdir:",
            arabicText = "اللَّهُمَّ إِنِّي ظَلَمْتُ نَفْسِي ظُلْمًا كَثِيرًا فَاغْفِرْ لِي مَغْفِرَةً مِنْ عِنْدِكَ",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Ben gerçekten nefsime çok zulmettim, günahları ancak Sen bağışlarsın, beni katından bir mağfiret ile bağışla, bana merhamet et, şüphesiz Sen çok bağışlayansın, çok merhametli olansın.”  (Buhârî, Ezân, 149; Deavât, 16, Tirmizî, De’avât, 98)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.52)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_117",
            title = "Büyük İstiaze Duası Peygamber -sallâllâhu aleyhi ve sellem- Efendimiz şöyle dua etmişlerdir:",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْعَجْزِ وَالْكَسَلِ وَغَلَبَةِ الدَّيْنِ وَقَهْرِ الرِّجَالِ",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Âcizlikten, tembellikten, korkaklıktan, cimrilikten, yaşlılığın getirdiği tâkatsizlik ve bunaklıktan, kasvetten (katı kalplilikten), gafletten, yokluktan, zilletten, mal ve hayır azlığından, meskenetten (kötü hâlden) Sana sığınırım. Nefsin doyma k bilmeyen ihtiyaç hissinden, küfürden, fâsıklıktan, hakka muhâlefetten ve ayrılıktan, nifaktan, süm’adan (amelleri insanların duyması için yapmaktan), riyâdan Sana sığınırım. Sağırlıktan, dilsizlikten, delilikten, cüzzamdan, barastan ve her türlü kötü ve müzmin hastalıklardan Sana sığınırım.”  (Buhâri, Tefsir, 16/1; Suyûtî, el-Câmiu’s-sağîr, no: 1489; Hâkim, el-Müstedrek, I, 712/1944)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.53)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_118",
            title = "Hidayet için Dua Peygamber -sallâllâhu aleyhi ve sellem- Efendimiz şöyle dua etmişlerdir:",
            arabicText = "اللَّهُمَّ اهْدِنِي فِيمَنْ هَدَيْتَ وَعَافِنِي فِيمَنْ عَافَيْتَ",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Hidayet ettiğin kimselerle birlikte bana da hidayet et, âfiyet verdiğin kimselerle birlikte bana da âfiyet ver, yüz çevirdiğin kimselerden benim de yüz çevirmemi nasip et, bana verdiğin nimetleri bereketli kıl, hükmettiğin şeylerin şerrinden beni koru, şüphesiz hü kmü Sen veriyorsun, Sana karşı hüküm verilemez. Şüphesiz ki Senin dost edindiğin kimseler rezil olmaz Sen, eksikliklerden münezzehsin ve şanı yüce olansın.”  (İbn Hıbbân, Ed’ıye, No: 945)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.54)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_119",
            title = "Dua #119",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْخُبُثِ وَالْخَبَائِثِ",
            transliteration = "",
            turkishMeaning = "“Allah’ım, şeytanların erkeklerinden ve dişilerinden sana sığınırım” derlerdi. (Buhârî, Deavât, 54)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.54)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_120",
            title = "Sizden biriniz heladan çıkarken:",
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي أَذْهَبَ عَنِّي الْأَذَى وَعَافَانِي",
            transliteration = "",
            turkishMeaning = "“«Benden bana eza veren şeyi gideren ve bana yarayacak şeyi bende tutan Allah’a hamd olsun.»  desin” (Suyûtî, el -Câmiu’s-Sağir, no: 574; Ali el -Müttakî, IX, 350/26390)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.55)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_121",
            title = "Dua #121",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ عَذَابِ الْقَبْرِ وَمِنْ عَذَابِ النَّارِ",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Kabir azâbından sana sığınırım. Cehennem azâbından Sana sığınırım. Hayatın ve ölümün fitnelerinden sana sığınırım. Deccâlin fitnelerinden sana sığınırım.” (Buhârî, Ezan, 149)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.55)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_122",
            title = "Her kim günde yüz kere:",
            arabicText = "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
            transliteration = "",
            turkishMeaning = "“Allah’tan başka hiçbir ilâh yoktur, sâdece O vardır. O tektir ve şerîki (ortağı) yoktur. Mülk O’nundur, hamd de O’na mahsustur. O, her şeye kâdirdir/her şeye gücü yeter.”  derse o kimse için on köle azâd etmiş sevâbı verilir, yüz hasene yazılır, yüz günâhı silinir, o gün akşam oluncaya kadar bu ona şeytana karşı siper olur. Hiç bir kimse ecir bakımından onu geçemez, ancak  bunu ondan fazla söyleyen kimse müstesnâ.” (Buhârî, Ezân, 155; Tecrîd-i Sarîh Terc. 2/910-915)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.56)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_123",
            title = "Dua #123",
            arabicText = "اللَّهُمَّ اغْفِرْ لِي ذَنْبِي كُلَّهُ دِقَّهُ وَجِلَّهُ",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Bilerek ve hata ile işlediğim günahlarımı bağışla. Allah’ım!",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.56)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_124",
            title = "Haksızlıklar için Dua Peygamber -sallâllâhu aleyhi ve sellem- Efendimiz şöyle dua etmişlerdir:",
            arabicText = "اللَّهُمَّ اغْفِرْ لَنَا ذُنُوبَنَا وَظُلْمَنَا وَهَزْلَنَا وَجِدَّنَا",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Günahlarımızı, yaptığımız haksızlıkları, saçmalıklarımızı, bilerek ve ciddi olarak yaptıklarımızı bağışla, bunların hepsi bizde mevcuttur.” (Hâkim, De’avât, No:1916)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.57)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_125",
            title = "Dua #125",
            arabicText = "اللَّهُمَّ أَعُوذُ بِرِضَاكَ مِنْ سَخَطِكَ وَبِمُعَافَاتِكَ مِنْ عُقُوبَتِكَ",
            transliteration = "",
            turkishMeaning = "“Allâh’ım! Sen’in gazâbından Sen’in rızâna sığınırım. İkâbından affına sığınırım! Allâh’ım başka değil, Sen’den yine Sana sığınırım. Sen’i hakkıyla senâ etmekten âcizim. Sen Yüce Zâtını nasıl senâ ettiysen öylesin!” (Müslim, Salât, 222)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.57)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_126",
            title = "Dua #126",
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            transliteration = "",
            turkishMeaning = "“Öldürdükten sonra bizi dirilten Allah’a hamd olsun. Dönüş ancak O’nadır.” (Buhârî, Deavât, 8)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.58)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_127",
            title = "Yemek Duası Türkçe Okunuşu:",
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مُسْلِمِينَ",
            transliteration = "",
            turkishMeaning = "“Yâ Rabb! Sana, pek çok ve riya gibi şeylerden uzak ve yümn ü bereketi bulunan, nezd -i ulûhiyyetinde makbul olup merdûd olmayacak derece -i kemâl-i ihlâs üzere ve hiç bir sûrette kâfi görmiyeceğimiz ve dâima yapmaya devam edeceğimiz ve hiç bir surette bırakmıyacağımı z ve kendisinden hiç bir vakit istiğna göstermiyeceğimiz bir hamd ile sana hamdederiz. Sen bizim Rabbimizsin; yani nîmetin her türlüsü ile bizi besleyen, yaşatansın.”  (Buhârî, Et’ime, 54)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.58)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_128",
            title = "Dua #128",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْكَسَلِ وَالْهَرَمِ وَالْمَأْثَمِ وَالْمَغْرَمِ",
            transliteration = "",
            turkishMeaning = "“Allahım, tenbellikten, bunaklık vâkî olacak derecede ihtiyarlıktan, ihtiyarlık çöküntüsünden, ma’sıyet mahallerinde bulunmakdan, borçluluktan, kabir fitnesinden, kabir azâbından, cehennemin fitnesinden, cehennemin azâbından ve zenginlik fitnesinden sana s ığınırım. Fakîrliğin fitnesinden de sana sığınırım. el -Mesîhu’d-Deccâl’in fitnesinden de Sana sığınırım. Allah’ım hatâlarımı kar ve dolu suyu ile yıka. Beyaz bir elbiseyi kirlerden temizlediğin gibi kalbimi de hatâlardan temizle. Benimle hatâlarımın arasın ı, maşrıkla mağribin arasını uzak kıldığın gibi uzak kıl.” (Buhârî, Deavât, 39)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.59)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_129",
            title = "Dua #129",
            arabicText = "اللَّهُمَّ انْفَعْنِي بِمَا عَلَّمْتَنِي وَعَلِّمْنِي مَا يَنْفَعُنِي وَزِدْنِي عِلْمًا",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Bana öğrettiğin şeyleri hakkımda faydalı eyle, bana fayda verecek şeyleri öğret, beni, bana fayda verecek ilim ile nasiplendir.”  (Hâkim, De’avât, No: 1879, I, 510)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.60)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_130",
            title = "Dua #130",
            arabicText = "اللَّهُمَّ اغْفِرْ لِي مَا أَسْرَرْتُ وَمَا أَعْلَنْتُ وَمَا أَخْطَأْتُ وَمَا عَمَدْتُ",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Gizli olarak  işlediğim günahlarımı, açıktan işlediğim günahlarımı, hatâen işlediğim ve bilerek yaptığım günahlarımı, bildiğim ve bilmediğim bütün günahlarımı bağışla.”  (Hâkim, De’avât, No: 1880, I, 510; bk. İbn Ebî Şeybe, Dua, 15, No: 29228)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.60)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_131",
            title = "Dua #131",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِعِزَّتِكَ لَا إِلَٰهَ إِلَّا أَنْتَ أَنْتَ الْحَيُّ الَّذِي لَا يَمُوتُ",
            transliteration = "",
            turkishMeaning = "“Ya Rabb! Senin îzzet ve kudretine sığınırım ki, senden başka hiç bir ilâh yoktur. Ve sen ölmezsin. Cin ve insanlar ise ölürler.”  (Buhârî, Eymân, 13; Tevhîd, 7; Müslim, Zikr, 68)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.61)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_132",
            title = "Dua #132",
            arabicText = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ كُلِّ شَيْطَانٍ وَهَامَّةٍ وَمِنْ كُلِّ عَيْنٍ لَامَّةٍ",
            transliteration = "",
            turkishMeaning = "“Bütün şeytanlardan ve bütün muzır şeylerden  (Yılan, Akrep gibi haşerâttan veyahud insanın şuûruna halel getirecek olan kâffe-i eşyadan) ve her bir isabet edici gözden Allah’ın tam kelimeleriyle (Kelâmullah ile, tam, kâmil, şâfî ve fâideli olan kelimeleriyle) Allah’a sığınırım.” (Buhârî, Enbiyâ, 10)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.61)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_133",
            title = "Dua #133",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِيشَةً نَقِيَّةً وَمِيتَةً سَوِيَّةً",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Senden düzgün bir yaşantı, temiz bir ölüm ve rezil rüsva olmadan Sana dönebilmeyi istiyorum.” (İbn Ebî Şeybe, Dua, 1, No: 29134)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.62)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_134",
            title = "Dua #134",
            arabicText = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
            transliteration = "",
            turkishMeaning = "“«Allah’ım! Sen çok affedicisin, affetmeyi seversin. Beni bağışla!» diye dua et!” buyurmuştur. (Tirmizî, Deavât, 84; İbn-i Mâce, Dua, 5)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.62)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_135",
            title = "RIZKIN BOLLAŞMASI VE BEREKETLENMESİ İÇİN DUA Arapça:",
            arabicText = "اللَّهُمَّ إِنِّي ضَعِيفٌ فَقَوِّ فِي رِضَاكَ ضَعْفِي",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Ben zayıfım, zaafımı Sen’in rızâ -yı şerîfini kazanma husûsunda kuvvetlendir. Nâsiyemden tutarak beni hayra sevkeyle!",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.63)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_136",
            title = "ALLAH’A SIĞINMA DUASI Arapça:",
            arabicText = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْقَسْوَةِ وَالْغَفْلَةِ وَالْعَيْلَةِ وَالذِّلَّةِ",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Âcizlikten, tembellikten, korkaklıktan, cimrilikten, yaşlılığın getirdiği tâkatsizlik ve bunaklıktan, kasvetten (katı kalplilikten), gafletten, yokluktan, zilletten, mal ve hayır azlığından, meskenetten (kötü hâlden) Sana sığınırım. Nefsin doymak bilmeyen ihtiyaç hissinden, küfürden, fâsıklıktan, hakka muhâlefetten ve ayrılıktan, nifaktan, süm’adan (amelleri insanların duyması için yapmaktan), riyâdan Sana sığınırım. Sağırlıktan, dilsizlikten, delilikten, cüzzamdan, barastan ve her türlü kötü ve müzmin hast alıklardan Sana sığınırım.”  (Buhâri, Tefsir, 16/1; Suyûtî, el -Câmiu’s-sağîr, no: 1489; Hâkim, el - Müstedrek, I, 712/1944)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.64)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_137",
            title = "Arapça:",
            arabicText = "اللَّهُمَّ اجْعَلْنِي مِنَ الَّذِينَ إِذَا أَحْسَنُوا اسْتَبْشَرُوا وَإِذَا أَسَاءُوا اسْتَغْفَرُوا",
            transliteration = "",
            turkishMeaning = "“Allah’ım! Beni, iyilik yaptığında sevinen, kötülük yaptığında ise hemen hatasını anlayıp istiğfâr eden kullarından eyle!”  (İbn-i Mâce, Edeb, 57; Suyûtî, el - Câmiu’s-sağîr, no: 1462)",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.65)",
            targetCount = 1
        ),
        ZikirItem(
            id = "khd_138",
            title = "EKSERİYETLE OKUDUĞU DUASI",
            arabicText = "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ",
            transliteration = "",
            turkishMeaning = "“Ey kalbleri çekip çeviren Rabbim! Kalbimi dînin üzere sâbit kıl.”  idi.",
            sourceCitation = "Kur'an ve Hadislerde Geçen Dualar (s.65)",
            targetCount = 1
        )
            )
        )
    )
}
