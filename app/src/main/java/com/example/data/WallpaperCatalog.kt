package com.example.data

object WallpaperCatalog {

    private data class ScenicSeed(
        val picsumId: Int,
        val titleUz: String,
        val atmosphere: AtmosphereType,
        val primary: Long,
        val secondary: Long,
        val accent: Long
    )

    // Curated real nature, mountain, snow, lake, waterfall, sunset, forest & sky photographs
    private val scenicPool = listOf(
        ScenicSeed(10, "Tinch O'rmon va Ko'l", AtmosphereType.MIST, 0xFF0E2433, 0xFF1E3A5F, 0xFFE0F2FE),
        ScenicSeed(11, "Yashil Tog' Vodiysi", AtmosphereType.MIST, 0xFF0C2A24, 0xFF1D4E3E, 0xFFA7F3D0),
        ScenicSeed(12, "Sokin Dengiz Sohili", AtmosphereType.RAIN, 0xFF0A2239, 0xFF1D4E78, 0xFFBAE6FD),
        ScenicSeed(13, "Qoyali Okean Qirg'og'i", AtmosphereType.RAIN, 0xFF102A43, 0xFF334E68, 0xFFE0F2FE),
        ScenicSeed(14, "Moviy Dengiz To'lqini", AtmosphereType.RAIN, 0xFF0B2545, 0xFF134074, 0xFF93C5FD),
        ScenicSeed(15, "Sharshara va Toshlar", AtmosphereType.RAIN, 0xFF082032, 0xFF2C394B, 0xFFBAE6FD),
        ScenicSeed(16, "Tumanli Dengiz Ufqi", AtmosphereType.MIST, 0xFF10253A, 0xFF284B63, 0xFFE2E8F0),
        ScenicSeed(17, "Yashil So'qmoq va Daraxtlar", AtmosphereType.LEAVES, 0xFF0B2418, 0xFF1B4332, 0xFFFDE68A),
        ScenicSeed(18, "Maysazor va Tog' Shamoli", AtmosphereType.LEAVES, 0xFF132A13, 0xFF31572C, 0xFFD9F99D),
        ScenicSeed(19, "O'rmon Tongi Tumani", AtmosphereType.MIST, 0xFF1B263B, 0xFF415A77, 0xFFE0E1DD),
        ScenicSeed(25, "Bahorgi Daraxt Gullari", AtmosphereType.PETALS, 0xFF2B193D, 0xFF44318D, 0xFFFBCFE8),
        ScenicSeed(28, "Qalin Ignabargli O'rmon", AtmosphereType.SNOW, 0xFF0A1F2C, 0xFF1B3B4B, 0xFFF0F9FF),
        ScenicSeed(29, "Qorli Alp Cho'qqilari", AtmosphereType.SNOW, 0xFF0D1B2A, 0xFF1B263B, 0xFFE0F2FE),
        ScenicSeed(37, "Toshli Sohil Manzarasi", AtmosphereType.MIST, 0xFF0F2027, 0xFF203A43, 0xFFBAE6FD),
        ScenicSeed(43, "Tumanli Shahar Ufqi", AtmosphereType.MIST, 0xFF141E30, 0xFF243B55, 0xFFCBD5E1),
        ScenicSeed(48, "Sokin Ko'l va Qayiq", AtmosphereType.MIST, 0xFF0F2027, 0xFF2C5364, 0xFFE0F2FE),
        ScenicSeed(49, "Kuzgi Oltin Dalalar", AtmosphereType.LEAVES, 0xFF2C1810, 0xFF5C3D2E, 0xFFFCD34D),
        ScenicSeed(54, "Baland Tog' Qoyalari", AtmosphereType.SNOW, 0xFF0E1B2A, 0xFF2B4162, 0xFFF8FAFC),
        ScenicSeed(57, "Quyosh Botayotgan Ko'l", AtmosphereType.STARS, 0xFF1F1627, 0xFF512B58, 0xFFFDE68A),
        ScenicSeed(65, "Sahro va Quyosh Nuri", AtmosphereType.MIST, 0xFF2B1B12, 0xFF6B4226, 0xFFFDE68A),
        ScenicSeed(70, "Yomg'irli Tumanli Yo'l", AtmosphereType.RAIN, 0xFF111827, 0xFF374151, 0xFFCBD5E1),
        ScenicSeed(71, "Yulduzli Osmondagi Tog'", AtmosphereType.STARS, 0xFF090D16, 0xFF1E293B, 0xFFE0F2FE),
        ScenicSeed(74, "Moviy Ko'rfaz Sohili", AtmosphereType.MIST, 0xFF0A243B, 0xFF1E4D78, 0xFFBAE6FD),
        ScenicSeed(77, "Toshloq Daryo Oqimi", AtmosphereType.RAIN, 0xFF14242E, 0xFF2F4858, 0xFFE0F2FE),
        ScenicSeed(81, "Qishki Qayin O'rmoni", AtmosphereType.SNOW, 0xFF102030, 0xFF29435C, 0xFFFFFFFF),
        ScenicSeed(84, "Tungi Ko'prik va Chiroqlar", AtmosphereType.STARS, 0xFF090E1A, 0xFF1E293B, 0xFFFDE68A),
        ScenicSeed(88, "Oqshom Shafaqi", AtmosphereType.STARS, 0xFF1F152B, 0xFF4A2545, 0xFFFDA4AF),
        ScenicSeed(92, "Qishloq Dalasi va Osmon", AtmosphereType.MIST, 0xFF1A281E, 0xFF3E5641, 0xFFFEF3C7),
        ScenicSeed(98, "Oltin Bug'doy Maydoni", AtmosphereType.LEAVES, 0xFF2A1F0D, 0xFF654321, 0xFFFDE047),
        ScenicSeed(101, "Tosh Qal'a va Tog'lar", AtmosphereType.MIST, 0xFF16202A, 0xFF2C3E50, 0xFFE2E8F0),
        ScenicSeed(104, "Tinch Yalpiz Rangli Bog'", AtmosphereType.PETALS, 0xFF1E292B, 0xFF3A5A5C, 0xFFFBCFE8),
        ScenicSeed(110, "Keng Sahro va Bulutlar", AtmosphereType.MIST, 0xFF281C14, 0xFF5D4037, 0xFFFDE68A),
        ScenicSeed(115, "Yomg'ir Tomchilagan Barglar", AtmosphereType.RAIN, 0xFF0E241C, 0xFF1B4332, 0xFFBAE6FD),
        ScenicSeed(118, "Kuzgi Xazonrezgi Yo'l", AtmosphereType.LEAVES, 0xFF2E1709, 0xFF6A2E14, 0xFFFDBA74),
        ScenicSeed(120, "Tungi Yulduzli Koinot", AtmosphereType.STARS, 0xFF050814, 0xFF111827, 0xFFF8FAFC),
        ScenicSeed(124, "Kema va Moviy Dengiz", AtmosphereType.RAIN, 0xFF0A2342, 0xFF2CA58D, 0xFFE0F2FE),
        ScenicSeed(127, "Yashil O'rmon Chuqurligi", AtmosphereType.LEAVES, 0xFF0B2216, 0xFF1E4620, 0xFFBBF7D0),
        ScenicSeed(128, "Qorli Qishki Vodiy", AtmosphereType.SNOW, 0xFF0C1C2E, 0xFF244363, 0xFFF8FAFC),
        ScenicSeed(129, "Bahorgi Gullagan Bog'", AtmosphereType.PETALS, 0xFF291D30, 0xFF513B56, 0xFFF9A8D4),
        ScenicSeed(134, "Ko'prik va Tumanli Daryo", AtmosphereType.MIST, 0xFF121C26, 0xFF2D3E50, 0xFFE2E8F0),
        ScenicSeed(136, "Baland Qorli Cho'qqilar", AtmosphereType.SNOW, 0xFF0A192F, 0xFF1E3A5F, 0xFFFFFFFF),
        ScenicSeed(141, "Sahro Qum Barxanlari", AtmosphereType.MIST, 0xFF2E1D0E, 0xFF7C4D25, 0xFFFDE68A),
        ScenicSeed(142, "Qadimiy Qasr va Ko'l", AtmosphereType.MIST, 0xFF152238, 0xFF2A4066, 0xFFE2E8F0),
        ScenicSeed(147, "Tinch Okean Qoyasi", AtmosphereType.RAIN, 0xFF0A1E30, 0xFF1D4463, 0xFFBAE6FD),
        ScenicSeed(152, "Binafsha Tog' Shafaqi", AtmosphereType.PETALS, 0xFF241634, 0xFF4B2D6E, 0xFFFBCFE8),
        ScenicSeed(155, "Muzli Daryo va Qor", AtmosphereType.SNOW, 0xFF0B1F33, 0xFF234B6E, 0xFFF0F9FF),
        ScenicSeed(162, "Okean O'rtasidagi Qoya", AtmosphereType.RAIN, 0xFF0B2030, 0xFF1F425E, 0xFFBAE6FD),
        ScenicSeed(164, "Qorli Venetsiya Kanali", AtmosphereType.SNOW, 0xFF10253B, 0xFF2B4C6F, 0xFFE0F2FE),
        ScenicSeed(165, "Kuzgi Daraxtlar Alangasi", AtmosphereType.LEAVES, 0xFF2E140B, 0xFF702814, 0xFFFDBA74),
        ScenicSeed(166, "Tumanli Tonggi Chaman", AtmosphereType.MIST, 0xFF142420, 0xFF2E4D45, 0xFFE2E8F0),
        ScenicSeed(167, "Qizg'ish Kuzgi Barglar", AtmosphereType.LEAVES, 0xFF2B120C, 0xFF6B2418, 0xFFFCA5A5),
        ScenicSeed(168, "Toshli Tog' Soyi", AtmosphereType.RAIN, 0xFF11212D, 0xFF253745, 0xFFE0F2FE),
        ScenicSeed(173, "Qishki Muzlagan Ko'l", AtmosphereType.SNOW, 0xFF0B1D2E, 0xFF1E3F5E, 0xFFFFFFFF),
        ScenicSeed(174, "Bulutlar Ostidagi Vodiy", AtmosphereType.MIST, 0xFF15202B, 0xFF2E4359, 0xFFF1F5F9),
        ScenicSeed(177, "Sokin Kechki Tog'lar", AtmosphereType.STARS, 0xFF0C1424, 0xFF1E2D4A, 0xFFCBD5E1),
        ScenicSeed(179, "To'lqin Urgan Qirg'oq", AtmosphereType.RAIN, 0xFF0A2033, 0xFF1C4363, 0xFFBAE6FD),
        ScenicSeed(184, "Oltin Quyosh Botishi", AtmosphereType.STARS, 0xFF29140E, 0xFF6E2F1A, 0xFFFCD34D),
        ScenicSeed(188, "Qorli Shahar Ko'chasi", AtmosphereType.SNOW, 0xFF111C2D, 0xFF293F5E, 0xFFE0F2FE),
        ScenicSeed(190, "Yashil O'rmon Nuri", AtmosphereType.LEAVES, 0xFF0E2618, 0xFF204D32, 0xFFFEF08A),
        ScenicSeed(191, "Tog' Yo'li va Bulutlar", AtmosphereType.MIST, 0xFF13202E, 0xFF2C4259, 0xFFE2E8F0)
    )

    val allWallpapers: List<WallpaperItem> by lazy {
        buildList(300) {
            for (i in 0 until 100) {
                val s = scenicPool[i % scenicPool.size]
                val wave = i / scenicPool.size
                val isSnow = s.atmosphere == AtmosphereType.SNOW
                add(
                    WallpaperItem(
                        id = i + 1,
                        indexInCategory = i + 1,
                        title = "${s.titleUz} (Jonli #${i + 1})",
                        subtitle = "Haqiqiy manzara • ${s.atmosphere.labelUz} bilan jonli",
                        category = WallpaperCategory.LIVE,
                        atmosphere = s.atmosphere,
                        photoUrl = "https://picsum.photos/id/${s.picsumId}/1080/1920",
                        primaryColor = s.primary,
                        secondaryColor = s.secondary,
                        accentColor = s.accent,
                        isSnowy = isSnow,
                        speedMultiplier = 1.0f + wave * 0.15f,
                        seed = 1000 + i * 37
                    )
                )
            }

            for (i in 0 until 100) {
                val s = scenicPool[(i + 17) % scenicPool.size]
                val isSnow = s.atmosphere == AtmosphereType.SNOW
                add(
                    WallpaperItem(
                        id = 101 + i,
                        indexInCategory = i + 1,
                        title = "${s.titleUz} HD #${i + 1}",
                        subtitle = "Haqiqiy yuqori aniqlikdagi tabiat rasmi",
                        category = WallpaperCategory.STATIC,
                        atmosphere = s.atmosphere,
                        photoUrl = "https://picsum.photos/id/${s.picsumId}/1080/1920",
                        primaryColor = s.primary,
                        secondaryColor = s.secondary,
                        accentColor = s.accent,
                        isSnowy = isSnow,
                        speedMultiplier = 0f,
                        seed = 5000 + i * 53
                    )
                )
            }

            for (i in 0 until 100) {
                val s = scenicPool[(i + 31) % scenicPool.size]
                val wave = i / scenicPool.size
                val isSnow = s.atmosphere == AtmosphereType.SNOW
                add(
                    WallpaperItem(
                        id = 201 + i,
                        indexInCategory = i + 1,
                        title = "${s.titleUz} Motion #${i + 1}",
                        subtitle = "Haqiqiy manzara • ${s.atmosphere.labelUz} animatsiyasi",
                        category = WallpaperCategory.ANIMATED,
                        atmosphere = s.atmosphere,
                        photoUrl = "https://picsum.photos/id/${s.picsumId}/1080/1920",
                        primaryColor = s.primary,
                        secondaryColor = s.secondary,
                        accentColor = s.accent,
                        isSnowy = isSnow,
                        speedMultiplier = 1.15f + wave * 0.18f,
                        seed = 9000 + i * 71
                    )
                )
            }
        }
    }

    fun findById(id: Int): WallpaperItem = allWallpapers.firstOrNull { it.id == id } ?: allWallpapers.first()
}
