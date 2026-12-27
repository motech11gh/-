package com.example.data.model

data class JuzInfo(
    val number: Int,
    val arabicName: String,
    val transliteration: String,
    val startRef: String,
    val endRef: String,
    val ayahCount: Int,
    val surahs: List<String>,
)

object JuzCatalog {
    val all: List<JuzInfo> = listOf(
        JuzInfo(1, "آلم", "Alif Lam Mim", "Al-Fatihah 1:1", "Al-Baqarah 2:141", 148, listOf("Al-Fatihah", "Al-Baqarah")),
        JuzInfo(2, "سَيَقُولُ", "Sayaqul", "Al-Baqarah 2:142", "Al-Baqarah 2:252", 111, listOf("Al-Baqarah")),
        JuzInfo(3, "تِلْكَ الرُّسُلُ", "Tilkar Rusul", "Al-Baqarah 2:253", "Ali 'Imran 3:92", 126, listOf("Al-Baqarah", "Ali 'Imran")),
        JuzInfo(4, "لَنْ تَنَالُوا", "Lan Tanalu", "Ali 'Imran 3:93", "An-Nisa 4:23", 131, listOf("Ali 'Imran", "An-Nisa")),
        JuzInfo(5, "وَالْمُحْصَنَاتُ", "Wal Muhsanat", "An-Nisa 4:24", "An-Nisa 4:147", 124, listOf("An-Nisa")),
        JuzInfo(6, "لَا يُحِبُّ اللَّهُ", "La Yuhibbullah", "An-Nisa 4:148", "Al-Ma'idah 5:81", 110, listOf("An-Nisa", "Al-Ma'idah")),
        JuzInfo(7, "وَإِذَا سَمِعُوا", "Wa Iza Sami'u", "Al-Ma'idah 5:82", "Al-An'am 6:110", 149, listOf("Al-Ma'idah", "Al-An'am")),
        JuzInfo(8, "وَلَوْ أَنَّنَا", "Wa Law Annana", "Al-An'am 6:111", "Al-A'raf 7:87", 142, listOf("Al-An'am", "Al-A'raf")),
        JuzInfo(9, "قَالَ الْمَلَأُ", "Qalal Mala'u", "Al-A'raf 7:88", "Al-Anfal 8:40", 159, listOf("Al-A'raf", "Al-Anfal")),
        JuzInfo(10, "وَاعْلَمُوا", "Wa A'lamu", "Al-Anfal 8:41", "At-Tawbah 9:92", 127, listOf("Al-Anfal", "At-Tawbah")),
        JuzInfo(11, "يَعْتَذِرُونَ", "Ya'tadhirun", "At-Tawbah 9:93", "Hud 11:5", 151, listOf("At-Tawbah", "Yunus", "Hud")),
        JuzInfo(12, "وَمَا مِنْ دَابَّةٍ", "Wa Ma Min Dabbah", "Hud 11:6", "Yusuf 12:52", 170, listOf("Hud", "Yusuf")),
        JuzInfo(13, "وَمَا أُبَرِّئُ", "Wa Ma Ubarri'u", "Yusuf 12:53", "Ibrahim 14:52", 154, listOf("Yusuf", "Ar-Ra'd", "Ibrahim")),
        JuzInfo(14, "رُبَمَا", "Rubama", "Al-Hijr 15:1", "An-Nahl 16:128", 227, listOf("Al-Hijr", "An-Nahl")),
        JuzInfo(15, "سُبْحَانَ الَّذِي", "Subhanalladhi", "Al-Isra 17:1", "Al-Kahf 18:74", 185, listOf("Al-Isra", "Al-Kahf")),
        JuzInfo(16, "قَالَ أَلَمْ", "Qala Alam", "Al-Kahf 18:75", "Taha 20:135", 269, listOf("Al-Kahf", "Maryam", "Taha")),
        JuzInfo(17, "اقْتَرَبَ", "Iqtaraba", "Al-Anbiya 21:1", "Al-Hajj 22:78", 190, listOf("Al-Anbiya", "Al-Hajj")),
        JuzInfo(18, "قَدْ أَفْلَحَ", "Qad Aflaha", "Al-Mu'minun 23:1", "Al-Furqan 25:20", 202, listOf("Al-Mu'minun", "An-Nur", "Al-Furqan")),
        JuzInfo(19, "وَقَالَ الَّذِينَ", "Wa Qalalladhina", "Al-Furqan 25:21", "An-Naml 27:55", 339, listOf("Al-Furqan", "Ash-Shu'ara", "An-Naml")),
        JuzInfo(20, "أَمَّنْ خَلَقَ", "Amman Khalaqa", "An-Naml 27:56", "Al-'Ankabut 29:45", 171, listOf("An-Naml", "Al-Qasas", "Al-'Ankabut")),
        JuzInfo(21, "اتْلُ مَا أُوحِيَ", "Utlu Ma Uhiya", "Al-'Ankabut 29:46", "Al-Ahzab 33:30", 178, listOf("Al-'Ankabut", "Ar-Rum", "Luqman", "As-Sajdah", "Al-Ahzab")),
        JuzInfo(22, "وَمَنْ يَقْنُتْ", "Wa Man Yaqnut", "Al-Ahzab 33:31", "Ya-Sin 36:27", 169, listOf("Al-Ahzab", "Saba", "Fatir", "Ya-Sin")),
        JuzInfo(23, "وَمَا لِيَ", "Wa Ma Liya", "Ya-Sin 36:28", "Az-Zumar 39:31", 357, listOf("Ya-Sin", "As-Saffat", "Sad", "Az-Zumar")),
        JuzInfo(24, "فَمَنْ أَظْلَمُ", "Faman Azlamu", "Az-Zumar 39:32", "Fussilat 41:46", 175, listOf("Az-Zumar", "Ghafir", "Fussilat")),
        JuzInfo(25, "إِلَيْهِ يُرَدُّ", "Ilayhi Yuraddu", "Fussilat 41:47", "Al-Jathiyah 45:37", 246, listOf("Fussilat", "Ash-Shura", "Az-Zukhruf", "Ad-Dukhan", "Al-Jathiyah")),
        JuzInfo(26, "حم", "Ha Mim", "Al-Ahqaf 46:1", "Adh-Dhariyat 51:30", 195, listOf("Al-Ahqaf", "Muhammad", "Al-Fath", "Al-Hujurat", "Qaf", "Adh-Dhariyat")),
        JuzInfo(27, "قَالَ فَمَا خَطْبُكُمْ", "Qala Fama Khatbukum", "Adh-Dhariyat 51:31", "Al-Hadid 57:29", 399, listOf("Adh-Dhariyat", "At-Tur", "An-Najm", "Al-Qamar", "Ar-Rahman", "Al-Waqi'ah", "Al-Hadid")),
        JuzInfo(28, "قَدْ سَمِعَ اللَّهُ", "Qad Sami'allah", "Al-Mujadila 58:1", "At-Tahrim 66:12", 137, listOf("Al-Mujadila", "Al-Hashr", "Al-Mumtahanah", "As-Saff", "Al-Jumu'ah", "Al-Munafiqun", "At-Taghabun", "At-Talaq", "At-Tahrim")),
        JuzInfo(29, "تَبَارَكَ الَّذِي", "Tabarakalladhi", "Al-Mulk 67:1", "Al-Mursalat 77:50", 431, listOf("Al-Mulk", "Al-Qalam", "Al-Haqqah", "Al-Ma'arij", "Nuh", "Al-Jinn", "Al-Muzzammil", "Al-Muddaththir", "Al-Qiyamah", "Al-Insan", "Al-Mursalat")),
        JuzInfo(30, "عَمَّ", "Amma", "An-Naba 78:1", "An-Nas 114:6", 564, listOf("An-Naba", "An-Nazi'at", "'Abasa", "At-Takwir", "Al-Infitar", "Al-Mutaffifin", "Al-Inshiqaq", "Al-Buruj", "At-Tariq", "Al-A'la", "Al-Ghashiyah", "Al-Fajr", "Al-Balad", "Ash-Shams", "Al-Layl", "Ad-Duha", "Ash-Sharh", "At-Tin", "Al-'Alaq", "Al-Qadr", "Al-Bayyinah", "Az-Zalzalah", "Al-'Adiyat", "Al-Qari'ah", "At-Takathur", "Al-'Asr", "Al-Humazah", "Al-Fil", "Quraysh", "Al-Ma'un", "Al-Kawthar", "Al-Kafirun", "An-Nasr", "Al-Masad", "Al-Ikhlas", "Al-Falaq", "An-Nas")),
    )

    fun byNumber(number: Int): JuzInfo =
        all.firstOrNull { it.number == number } ?: all.last()

    fun formatJuzSelection(selected: Collection<Int>): String {
        val sorted = selected.sorted()
        if (sorted.isEmpty()) return "None"
        if (sorted.size == 30) return "All 30 Juz"
        if (sorted.size == 1) return "Juz ${sorted.first()}"
        val isContiguous = sorted.zipWithNext().all { (a, b) -> b == a + 1 }
        return if (isContiguous) {
            "Juz ${sorted.first()}–${sorted.last()}"
        } else if (sorted.size <= 4) {
            "Juz ${sorted.joinToString(", ")}"
        } else {
            "${sorted.size} Juz (${sorted.take(2).joinToString(", ")}…)"
        }
    }
}
