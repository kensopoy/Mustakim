package com.haydinamaza.app.data

import com.haydinamaza.app.model.City

data class WorldCountry(
    val code: String,
    val flag: String,
    val name: String,
    val cities: List<City>
)

object WorldCities {
    val countries: List<WorldCountry> = listOf(
        WorldCountry(
            code = "AZ", flag = "🇦🇿", name = "Azerbaycan",
            cities = listOf(
                City(0, "Bakü (Azerbaycan)", 40.4093, 49.8671, "Asia/Baku"),
                City(0, "Gence (Azerbaycan)", 40.6828, 46.3606, "Asia/Baku"),
                City(0, "Sumgayıt (Azerbaycan)", 40.5855, 49.6317, "Asia/Baku"),
                City(0, "Nahçıvan (Azerbaycan)", 39.2089, 45.4122, "Asia/Baku"),
                City(0, "Şeki (Azerbaycan)", 41.1919, 47.1706, "Asia/Baku"),
                City(0, "Lenkeran (Azerbaycan)", 38.7543, 48.8506, "Asia/Baku")
            )
        ),
        WorldCountry(
            code = "CY", flag = "🇹🇷", name = "Kuzey Kıbrıs (KKTC)",
            cities = listOf(
                City(0, "Lefkoşa (KKTC)", 35.1856, 33.3823, "Asia/Nicosia"),
                City(0, "Gazimağusa (KKTC)", 35.1174, 33.9410, "Asia/Nicosia"),
                City(0, "Girne (KKTC)", 35.3364, 33.3182, "Asia/Nicosia"),
                City(0, "Güzelyurt (KKTC)", 35.1987, 32.9923, "Asia/Nicosia")
            )
        ),
        WorldCountry(
            code = "DE", flag = "🇩🇪", name = "Almanya",
            cities = listOf(
                City(0, "Berlin (Almanya)", 52.5200, 13.4050, "Europe/Berlin"),
                City(0, "Münih (Almanya)", 48.1351, 11.5820, "Europe/Berlin"),
                City(0, "Frankfurt (Almanya)", 50.1109, 8.6821, "Europe/Berlin"),
                City(0, "Köln (Almanya)", 50.9375, 6.9603, "Europe/Berlin"),
                City(0, "Hamburg (Almanya)", 53.5511, 9.9937, "Europe/Berlin"),
                City(0, "Stuttgart (Almanya)", 48.7758, 9.1829, "Europe/Berlin"),
                City(0, "Düsseldorf (Almanya)", 51.2277, 6.7735, "Europe/Berlin"),
                City(0, "Dortmund (Almanya)", 51.5136, 7.4653, "Europe/Berlin"),
                City(0, "Essen (Almanya)", 51.4556, 7.0116, "Europe/Berlin"),
                City(0, "Nürnberg (Almanya)", 49.4521, 11.0767, "Europe/Berlin")
            )
        ),
        WorldCountry(
            code = "FR", flag = "🇫🇷", name = "Fransa",
            cities = listOf(
                City(0, "Paris (Fransa)", 48.8566, 2.3522, "Europe/Paris"),
                City(0, "Lyon (Fransa)", 45.7640, 4.8357, "Europe/Paris"),
                City(0, "Marsilya (Fransa)", 43.2965, 5.3698, "Europe/Paris"),
                City(0, "Strazburg (Fransa)", 48.5734, 7.7521, "Europe/Paris"),
                City(0, "Lille (Fransa)", 50.6292, 3.0573, "Europe/Paris")
            )
        ),
        WorldCountry(
            code = "NL", flag = "🇳🇱", name = "Hollanda",
            cities = listOf(
                City(0, "Amsterdam (Hollanda)", 52.3676, 4.9041, "Europe/Amsterdam"),
                City(0, "Rotterdam (Hollanda)", 51.9244, 4.4777, "Europe/Amsterdam"),
                City(0, "Lahey (Hollanda)", 52.0705, 4.3007, "Europe/Amsterdam"),
                City(0, "Utrecht (Hollanda)", 52.0907, 5.1214, "Europe/Amsterdam")
            )
        ),
        WorldCountry(
            code = "BE", flag = "🇧🇪", name = "Belçika",
            cities = listOf(
                City(0, "Brüksel (Belçika)", 50.8503, 4.3517, "Europe/Brussels"),
                City(0, "Anvers (Belçika)", 51.2194, 4.4025, "Europe/Brussels"),
                City(0, "Gent (Belçika)", 51.0543, 3.7174, "Europe/Brussels")
            )
        ),
        WorldCountry(
            code = "AT", flag = "🇦🇹", name = "Avusturya",
            cities = listOf(
                City(0, "Viyana (Avusturya)", 48.2082, 16.3738, "Europe/Vienna"),
                City(0, "Graz (Avusturya)", 47.0707, 15.4395, "Europe/Vienna"),
                City(0, "Linz (Avusturya)", 48.3069, 14.2858, "Europe/Vienna"),
                City(0, "Salzburg (Avusturya)", 47.8095, 13.0550, "Europe/Vienna")
            )
        ),
        WorldCountry(
            code = "CH", flag = "🇨🇭", name = "İsviçre",
            cities = listOf(
                City(0, "Zürih (İsviçre)", 47.3769, 8.5417, "Europe/Zurich"),
                City(0, "Cenevre (İsviçre)", 46.2044, 6.1432, "Europe/Zurich"),
                City(0, "Basel (İsviçre)", 47.5596, 7.5886, "Europe/Zurich"),
                City(0, "Bern (İsviçre)", 46.9480, 7.4474, "Europe/Zurich")
            )
        ),
        WorldCountry(
            code = "GB", flag = "🇬🇧", name = "Birleşik Krallık",
            cities = listOf(
                City(0, "Londra (İngiltere)", 51.5074, -0.1278, "Europe/London"),
                City(0, "Birmingham (İngiltere)", 52.4862, -1.8904, "Europe/London"),
                City(0, "Manchester (İngiltere)", 53.4808, -2.2426, "Europe/London"),
                City(0, "Edinburgh (İskoçya)", 55.9533, -3.1883, "Europe/London")
            )
        ),
        WorldCountry(
            code = "SA", flag = "🇸🇦", name = "Suudi Arabistan",
            cities = listOf(
                City(0, "Mekke (Suudi Arabistan)", 21.4225, 39.8262, "Asia/Riyadh"),
                City(0, "Medine (Suudi Arabistan)", 24.4672, 39.6111, "Asia/Riyadh"),
                City(0, "Riyad (Suudi Arabistan)", 24.7136, 46.6753, "Asia/Riyadh"),
                City(0, "Cidde (Suudi Arabistan)", 21.4858, 39.1925, "Asia/Riyadh")
            )
        ),
        WorldCountry(
            code = "BA", flag = "🇧🇦", name = "Bosna Hersek",
            cities = listOf(
                City(0, "Saraybosna (Bosna Hersek)", 43.8563, 18.4131, "Europe/Sarajevo"),
                City(0, "Mostar (Bosna Hersek)", 43.3438, 17.8078, "Europe/Sarajevo"),
                City(0, "Tuzla (Bosna Hersek)", 44.5384, 18.6671, "Europe/Sarajevo")
            )
        ),
        WorldCountry(
            code = "XK", flag = "🇽🇰", name = "Kosova",
            cities = listOf(
                City(0, "Priştine (Kosova)", 42.6629, 21.1655, "Europe/Belgrade"),
                City(0, "Prizren (Kosova)", 42.2153, 20.7415, "Europe/Belgrade")
            )
        ),
        WorldCountry(
            code = "AL", flag = "🇦🇱", name = "Arnavutluk",
            cities = listOf(
                City(0, "Tiran (Arnavutluk)", 41.3275, 19.8187, "Europe/Tirane"),
                City(0, "İşkodra (Arnavutluk)", 42.0693, 19.5033, "Europe/Tirane")
            )
        ),
        WorldCountry(
            code = "MK", flag = "🇲🇰", name = "Kuzey Makedonya",
            cities = listOf(
                City(0, "Üsküp (K. Makedonya)", 41.9981, 21.4254, "Europe/Skopje"),
                City(0, "Kalkandelen (K. Makedonya)", 42.0069, 20.9715, "Europe/Skopje")
            )
        ),
        WorldCountry(
            code = "KZ", flag = "🇰🇿", name = "Kazakistan",
            cities = listOf(
                City(0, "Astana (Kazakistan)", 51.1605, 71.4704, "Asia/Almaty"),
                City(0, "Almatı (Kazakistan)", 43.2220, 76.8512, "Asia/Almaty"),
                City(0, "Türkistan (Kazakistan)", 43.2973, 68.2517, "Asia/Qyzylorda")
            )
        ),
        WorldCountry(
            code = "UZ", flag = "🇺🇿", name = "Özbekistan",
            cities = listOf(
                City(0, "Taşkent (Özbekistan)", 41.2995, 69.2401, "Asia/Tashkent"),
                City(0, "Semerkant (Özbekistan)", 39.6542, 66.9597, "Asia/Samarkand"),
                City(0, "Buhara (Özbekistan)", 39.7747, 64.4286, "Asia/Samarkand")
            )
        ),
        WorldCountry(
            code = "KG", flag = "🇰🇬", name = "Kırgızistan",
            cities = listOf(
                City(0, "Bişkek (Kırgızistan)", 42.8746, 74.5698, "Asia/Bishkek"),
                City(0, "Oş (Kırgızistan)", 40.5140, 72.8161, "Asia/Bishkek")
            )
        ),
        WorldCountry(
            code = "TM", flag = "🇹🇲", name = "Türkmenistan",
            cities = listOf(
                City(0, "Aşkabat (Türkmenistan)", 37.9601, 58.3261, "Asia/Ashgabat")
            )
        ),
        WorldCountry(
            code = "EG", flag = "🇪🇬", name = "Mısır",
            cities = listOf(
                City(0, "Kahire (Mısır)", 30.0444, 31.2357, "Africa/Cairo"),
                City(0, "İskenderiye (Mısır)", 31.2001, 29.9187, "Africa/Cairo")
            )
        ),
        WorldCountry(
            code = "PS", flag = "🇵🇸", name = "Filistin",
            cities = listOf(
                City(0, "Kudüs (Filistin)", 31.7683, 35.2137, "Asia/Jerusalem"),
                City(0, "Gazze (Filistin)", 31.5017, 34.4668, "Asia/Gaza")
            )
        ),
        WorldCountry(
            code = "JO", flag = "🇯🇴", name = "Ürdün",
            cities = listOf(
                City(0, "Amman (Ürdün)", 31.9454, 35.9284, "Asia/Amman")
            )
        ),
        WorldCountry(
            code = "AE", flag = "🇦🇪", name = "Birleşik Arap Emirlikleri",
            cities = listOf(
                City(0, "Dubai (BAE)", 25.2048, 55.2708, "Asia/Dubai"),
                City(0, "Abu Dabi (BAE)", 24.4539, 54.3773, "Asia/Dubai")
            )
        ),
        WorldCountry(
            code = "QA", flag = "🇶🇦", name = "Katar",
            cities = listOf(
                City(0, "Doha (Katar)", 25.2854, 51.5310, "Asia/Qatar")
            )
        ),
        WorldCountry(
            code = "MA", flag = "🇲🇦", name = "Fas",
            cities = listOf(
                City(0, "Kazablanka (Fas)", 33.5731, -7.5898, "Africa/Casablanca"),
                City(0, "Rabat (Fas)", 34.0209, -6.8416, "Africa/Casablanca"),
                City(0, "Marakeş (Fas)", 31.6295, -7.9811, "Africa/Casablanca")
            )
        ),
        WorldCountry(
            code = "PK", flag = "🇵🇰", name = "Pakistan",
            cities = listOf(
                City(0, "İslamabad (Pakistan)", 33.6844, 73.0479, "Asia/Karachi"),
                City(0, "Karaçi (Pakistan)", 24.8607, 67.0011, "Asia/Karachi"),
                City(0, "Lahor (Pakistan)", 31.5204, 74.3587, "Asia/Karachi")
            )
        ),
        WorldCountry(
            code = "ID", flag = "🇮🇩", name = "Endonezya",
            cities = listOf(
                City(0, "Cakarta (Endonezya)", -6.2088, 106.8456, "Asia/Jakarta"),
                City(0, "Surabaya (Endonezya)", -7.2575, 112.7521, "Asia/Jakarta")
            )
        ),
        WorldCountry(
            code = "MY", flag = "🇲🇾", name = "Malezya",
            cities = listOf(
                City(0, "Kuala Lumpur (Malezya)", 3.1390, 101.6869, "Asia/Kuala_Lumpur")
            )
        ),
        WorldCountry(
            code = "RU", flag = "🇷🇺", name = "Rusya",
            cities = listOf(
                City(0, "Moskova (Rusya)", 55.7558, 37.6173, "Europe/Moscow"),
                City(0, "Kazan (Rusya)", 55.7961, 49.1064, "Europe/Moscow"),
                City(0, "Grozni (Rusya)", 43.3184, 45.6981, "Europe/Moscow")
            )
        ),
        WorldCountry(
            code = "US", flag = "🇺🇸", name = "Amerika Birleşik Devletleri",
            cities = listOf(
                City(0, "New York (ABD)", 40.7128, -74.0060, "America/New_York"),
                City(0, "Washington D.C. (ABD)", 38.9072, -77.0369, "America/New_York"),
                City(0, "Chicago (ABD)", 41.8781, -87.6298, "America/Chicago"),
                City(0, "Los Angeles (ABD)", 34.0522, -118.2437, "America/Los_Angeles"),
                City(0, "Houston (ABD)", 29.7604, -95.3698, "America/Chicago")
            )
        ),
        WorldCountry(
            code = "CA", flag = "🇨🇦", name = "Kanada",
            cities = listOf(
                City(0, "Toronto (Kanada)", 43.6532, -79.3832, "America/Toronto"),
                City(0, "Montreal (Kanada)", 45.5017, -73.5673, "America/Toronto"),
                City(0, "Vancouver (Kanada)", 49.2827, -123.1207, "America/Vancouver")
            )
        ),
        WorldCountry(
            code = "AU", flag = "🇦🇺", name = "Avustralya",
            cities = listOf(
                City(0, "Sidney (Avustralya)", -33.8688, 151.2093, "Australia/Sydney"),
                City(0, "Melbourne (Avustralya)", -37.8136, 144.9631, "Australia/Melbourne")
            )
        ),
        WorldCountry(
            code = "SE", flag = "🇸🇪", name = "İsveç",
            cities = listOf(
                City(0, "Stockholm (İsveç)", 59.3293, 18.0686, "Europe/Stockholm"),
                City(0, "Göteborg (İsveç)", 57.7089, 11.9746, "Europe/Stockholm"),
                City(0, "Malmö (İsveç)", 55.6050, 13.0038, "Europe/Stockholm")
            )
        ),
        WorldCountry(
            code = "DK", flag = "🇩🇰", name = "Danimarka",
            cities = listOf(
                City(0, "Kopenhag (Danimarka)", 55.6761, 12.5683, "Europe/Copenhagen")
            )
        ),
        WorldCountry(
            code = "NO", flag = "🇳🇴", name = "Norveç",
            cities = listOf(
                City(0, "Oslo (Norveç)", 59.9139, 10.7522, "Europe/Oslo")
            )
        ),
        WorldCountry(
            code = "IT", flag = "🇮🇹", name = "İtalya",
            cities = listOf(
                City(0, "Roma (İtalya)", 41.9028, 12.4964, "Europe/Rome"),
                City(0, "Milano (İtalya)", 45.4642, 9.1900, "Europe/Rome")
            )
        ),
        WorldCountry(
            code = "ES", flag = "🇪🇸", name = "İspanya",
            cities = listOf(
                City(0, "Madrid (İspanya)", 40.4168, -3.7038, "Europe/Madrid"),
                City(0, "Barselona (İspanya)", 41.3874, 2.1686, "Europe/Madrid")
            )
        ),
        WorldCountry(
            code = "JP", flag = "🇯🇵", name = "Japonya",
            cities = listOf(
                City(0, "Tokyo (Japonya)", 35.6762, 139.6503, "Asia/Tokyo")
            )
        )
    )
}
