package com.haydinamaza.app.data

data class SurahInfo(
    val number: Int,
    val nameTr: String,
    val nameAr: String,
    val ayahCount: Int,
    val revelationPlace: String,
    val startPage: Int
)

data class JuzInfo(
    val number: Int,
    val nameTr: String,
    val startPage: Int
)

object QuranCatalog {

    val surahs: List<SurahInfo> = listOf(
        SurahInfo(1, "Fâtiha", "الفاتحة", 7, "Mekke", 1),
        SurahInfo(2, "Bakara", "البقرة", 286, "Medine", 2),
        SurahInfo(3, "Âl-i İmrân", "آل عمران", 200, "Medine", 50),
        SurahInfo(4, "Nisâ", "النساء", 176, "Medine", 77),
        SurahInfo(5, "Mâide", "المائدة", 120, "Medine", 106),
        SurahInfo(6, "En'âm", "الأنعام", 165, "Mekke", 128),
        SurahInfo(7, "A'râf", "الأعراف", 206, "Mekke", 151),
        SurahInfo(8, "Enfâl", "الأنفال", 75, "Medine", 177),
        SurahInfo(9, "Tevbe", "التوبة", 129, "Medine", 187),
        SurahInfo(10, "Yûnus", "يونس", 109, "Mekke", 208),
        SurahInfo(11, "Hûd", "هود", 123, "Mekke", 221),
        SurahInfo(12, "Yûsuf", "يوسف", 111, "Mekke", 235),
        SurahInfo(13, "Ra'd", "الرعد", 43, "Medine", 249),
        SurahInfo(14, "İbrâhîm", "إبراهيم", 52, "Mekke", 255),
        SurahInfo(15, "Hicr", "الحجر", 99, "Mekke", 262),
        SurahInfo(16, "Nahl", "النحل", 128, "Mekke", 267),
        SurahInfo(17, "İsrâ", "الإسراء", 111, "Mekke", 282),
        SurahInfo(18, "Kehf", "الكهف", 110, "Mekke", 293),
        SurahInfo(19, "Meryem", "مريم", 98, "Mekke", 305),
        SurahInfo(20, "Tâ-Hâ", "طه", 135, "Mekke", 312),
        SurahInfo(21, "Enbiyâ", "الأنبياء", 112, "Mekke", 322),
        SurahInfo(22, "Hac", "الحج", 78, "Medine", 332),
        SurahInfo(23, "Mü'minûn", "المؤمنون", 118, "Mekke", 342),
        SurahInfo(24, "Nûr", "النور", 64, "Medine", 350),
        SurahInfo(25, "Furkân", "الفرقان", 77, "Mekke", 359),
        SurahInfo(26, "Şuarâ", "الشعراء", 227, "Mekke", 367),
        SurahInfo(27, "Neml", "النمل", 93, "Mekke", 377),
        SurahInfo(28, "Kasas", "القصص", 88, "Mekke", 385),
        SurahInfo(29, "Ankebût", "العنكبوت", 69, "Mekke", 396),
        SurahInfo(30, "Rûm", "الروم", 60, "Mekke", 404),
        SurahInfo(31, "Lokmân", "لقمان", 34, "Mekke", 411),
        SurahInfo(32, "Secde", "السجدة", 30, "Mekke", 415),
        SurahInfo(33, "Ahzâb", "الأحزاب", 73, "Medine", 418),
        SurahInfo(34, "Sebe'", "سبأ", 54, "Mekke", 428),
        SurahInfo(35, "Fâtır", "فاطر", 45, "Mekke", 434),
        SurahInfo(36, "Yâsîn", "يس", 83, "Mekke", 440),
        SurahInfo(37, "Sâffât", "الصافات", 182, "Mekke", 446),
        SurahInfo(38, "Sâd", "ص", 88, "Mekke", 453),
        SurahInfo(39, "Zümer", "الزمر", 75, "Mekke", 458),
        SurahInfo(40, "Mü'min (Gâfir)", "غافر", 85, "Mekke", 467),
        SurahInfo(41, "Fussilet", "فصلت", 54, "Mekke", 477),
        SurahInfo(42, "Şûrâ", "الشورى", 53, "Mekke", 483),
        SurahInfo(43, "Zuhruf", "الزخرف", 89, "Mekke", 489),
        SurahInfo(44, "Duhân", "الدخان", 59, "Mekke", 496),
        SurahInfo(45, "Câsiye", "الجاثية", 37, "Mekke", 499),
        SurahInfo(46, "Ahkâf", "الأحقاف", 35, "Mekke", 502),
        SurahInfo(47, "Muhammed", "محمد", 38, "Medine", 507),
        SurahInfo(48, "Fetih", "الفتح", 29, "Medine", 511),
        SurahInfo(49, "Hucurât", "الحجرات", 18, "Medine", 515),
        SurahInfo(50, "Kâf", "ق", 45, "Mekke", 518),
        SurahInfo(51, "Zâriyât", "الذاريات", 60, "Mekke", 520),
        SurahInfo(52, "Tûr", "الطور", 49, "Mekke", 523),
        SurahInfo(53, "Necm", "النجم", 62, "Mekke", 526),
        SurahInfo(54, "Kamer", "القمر", 55, "Mekke", 528),
        SurahInfo(55, "Rahmân", "الرحمن", 78, "Medine", 531),
        SurahInfo(56, "Vâkıa", "الواقعة", 96, "Mekke", 534),
        SurahInfo(57, "Hadîd", "الحديد", 29, "Medine", 537),
        SurahInfo(58, "Mücâdele", "المجادلة", 22, "Medine", 542),
        SurahInfo(59, "Haşr", "الحشر", 24, "Medine", 545),
        SurahInfo(60, "Mümtehine", "الممتحنة", 13, "Medine", 549),
        SurahInfo(61, "Saff", "الصف", 14, "Medine", 551),
        SurahInfo(62, "Cuma", "الجمعة", 11, "Medine", 553),
        SurahInfo(63, "Münâfikûn", "المنافقون", 11, "Medine", 554),
        SurahInfo(64, "Tegâbün", "التغابن", 18, "Medine", 556),
        SurahInfo(65, "Talâk", "الطلاق", 12, "Medine", 558),
        SurahInfo(66, "Tahrîm", "التحريم", 12, "Medine", 560),
        SurahInfo(67, "Mülk", "الملك", 30, "Mekke", 562),
        SurahInfo(68, "Kalem", "القلم", 52, "Mekke", 564),
        SurahInfo(69, "Hâkka", "الحاقة", 52, "Mekke", 566),
        SurahInfo(70, "Meâric", "المعارج", 44, "Mekke", 568),
        SurahInfo(71, "Nûh", "نوح", 28, "Mekke", 570),
        SurahInfo(72, "Cin", "الجن", 28, "Mekke", 572),
        SurahInfo(73, "Müzzemmil", "المزمل", 20, "Mekke", 574),
        SurahInfo(74, "Müddessir", "المدثر", 56, "Mekke", 575),
        SurahInfo(75, "Kıyâmet", "القيامة", 40, "Mekke", 577),
        SurahInfo(76, "İnsân", "الإنسان", 31, "Medine", 578),
        SurahInfo(77, "Mürselât", "المرسلات", 50, "Mekke", 580),
        SurahInfo(78, "Nebe'", "النبأ", 40, "Mekke", 582),
        SurahInfo(79, "Nâziât", "النازعات", 46, "Mekke", 583),
        SurahInfo(80, "Abese", "عبس", 42, "Mekke", 585),
        SurahInfo(81, "Tekvîr", "التكوير", 29, "Mekke", 586),
        SurahInfo(82, "İnfitâr", "الإنفطار", 19, "Mekke", 587),
        SurahInfo(83, "Mutaffifîn", "المطففين", 36, "Mekke", 587),
        SurahInfo(84, "İnşikâk", "الإنشقاق", 25, "Mekke", 589),
        SurahInfo(85, "Burûc", "البروج", 22, "Mekke", 590),
        SurahInfo(86, "Târık", "الطارق", 17, "Mekke", 591),
        SurahInfo(87, "A'lâ", "الأعلى", 19, "Mekke", 591),
        SurahInfo(88, "Gâşiye", "الغاشية", 26, "Mekke", 592),
        SurahInfo(89, "Fecr", "الفجر", 30, "Mekke", 593),
        SurahInfo(90, "Beled", "البلد", 20, "Mekke", 594),
        SurahInfo(91, "Şems", "الشمس", 15, "Mekke", 595),
        SurahInfo(92, "Leyl", "الليل", 21, "Mekke", 595),
        SurahInfo(93, "Duhâ", "الضحى", 11, "Mekke", 596),
        SurahInfo(94, "İnşirâh", "الشرح", 8, "Mekke", 596),
        SurahInfo(95, "Tîn", "التين", 8, "Mekke", 597),
        SurahInfo(96, "Alak", "العلق", 19, "Mekke", 597),
        SurahInfo(97, "Kadir", "القدر", 5, "Mekke", 598),
        SurahInfo(98, "Beyyine", "البينة", 8, "Medine", 598),
        SurahInfo(99, "Zilzâl", "الزلزلة", 8, "Medine", 599),
        SurahInfo(100, "Âdiyât", "العاديات", 11, "Mekke", 599),
        SurahInfo(101, "Kâria", "القارعة", 11, "Mekke", 600),
        SurahInfo(102, "Tekâsür", "التكاثر", 8, "Mekke", 600),
        SurahInfo(103, "Asr", "العصر", 3, "Mekke", 601),
        SurahInfo(104, "Hümeze", "الهمزة", 9, "Mekke", 601),
        SurahInfo(105, "Fîl", "الفيل", 5, "Mekke", 601),
        SurahInfo(106, "Kureyş", "قريش", 4, "Mekke", 602),
        SurahInfo(107, "Mâûn", "الماعون", 7, "Mekke", 602),
        SurahInfo(108, "Kevser", "الكوثر", 3, "Mekke", 602),
        SurahInfo(109, "Kâfirûn", "الكافرون", 6, "Mekke", 603),
        SurahInfo(110, "Nasr", "النصر", 3, "Medine", 603),
        SurahInfo(111, "Tebbet (Mesed)", "المسد", 5, "Mekke", 603),
        SurahInfo(112, "İhlâs", "الإخلاص", 4, "Mekke", 604),
        SurahInfo(113, "Felak", "الفلق", 5, "Mekke", 604),
        SurahInfo(114, "Nâs", "الناس", 6, "Mekke", 604)
    )

    val juzList: List<JuzInfo> = listOf(
        JuzInfo(1, "1. Cüz • Elif Lâm Mîm", 1),
        JuzInfo(2, "2. Cüz • Seyekûlü", 22),
        JuzInfo(3, "3. Cüz • Tilke'r-Rusül", 42),
        JuzInfo(4, "4. Cüz • Len Tenâlü", 62),
        JuzInfo(5, "5. Cüz • Ve'l-Muhsanât", 82),
        JuzInfo(6, "6. Cüz • Lâ Yuhibbullâh", 102),
        JuzInfo(7, "7. Cüz • Ve İzâ Semiû", 121),
        JuzInfo(8, "8. Cüz • Ve Lev Ennenâ", 142),
        JuzInfo(9, "9. Cüz • Kâle'l-Meleü", 162),
        JuzInfo(10, "10. Cüz • Va'lemû", 182),
        JuzInfo(11, "11. Cüz • Ya'tezirûn", 201),
        JuzInfo(12, "12. Cüz • Ve Mâ Min Dâbbetin", 222),
        JuzInfo(13, "13. Cüz • Ve Mâ Überriü", 242),
        JuzInfo(14, "14. Cüz • Rubemâ", 262),
        JuzInfo(15, "15. Cüz • Sübhânellezî", 282),
        JuzInfo(16, "16. Cüz • Kâle Elem", 302),
        JuzInfo(17, "17. Cüz • İkterabe", 322),
        JuzInfo(18, "18. Cüz • Kad Efleha", 342),
        JuzInfo(19, "19. Cüz • Ve Kâle'llezîne", 362),
        JuzInfo(20, "20. Cüz • Emmen Halaka", 382),
        JuzInfo(21, "21. Cüz • Ütlü Mâ Ûhiye", 402),
        JuzInfo(22, "22. Cüz • Ve Men Yaknüt", 422),
        JuzInfo(23, "23. Cüz • Ve Mâ Liye", 442),
        JuzInfo(24, "24. Cüz • Femen Azlemü", 462),
        JuzInfo(25, "25. Cüz • İleyhi Yüraddü", 482),
        JuzInfo(26, "26. Cüz • Hâ Mîm", 502),
        JuzInfo(27, "27. Cüz • Kâle Femâ Hatbüküm", 522),
        JuzInfo(28, "28. Cüz • Kad Semiallâh", 542),
        JuzInfo(29, "29. Cüz • Tebârekellezî", 562),
        JuzInfo(30, "30. Cüz • Amme (Cüz)", 582)
    )

    fun surahForPage(mushafPage: Int): SurahInfo {
        return surahs.lastOrNull { it.startPage <= mushafPage } ?: surahs.first()
    }

    fun juzForPage(mushafPage: Int): JuzInfo {
        return juzList.lastOrNull { it.startPage <= mushafPage } ?: juzList.first()
    }

    fun mushafPageToPdfIndex(mushafPage: Int, totalPdfPages: Int): Int {
        if (totalPdfPages <= 0) return 0
        return if (totalPdfPages == 605) {
            if (mushafPage <= 1) 0 else mushafPage.coerceIn(1, totalPdfPages - 1)
        } else {
            (mushafPage - 1).coerceIn(0, totalPdfPages - 1)
        }
    }

    fun pdfIndexToMushafPage(pdfIndex: Int, totalPdfPages: Int): Int {
        return if (totalPdfPages == 605) {
            if (pdfIndex <= 1) 1 else pdfIndex.coerceIn(1, 604)
        } else {
            (pdfIndex + 1).coerceIn(1, 604)
        }
    }
}
