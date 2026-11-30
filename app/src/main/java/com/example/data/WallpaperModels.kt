package com.example.data

enum class WallpaperCategory(val labelUz: String) {
    LIVE("Jonli Fon"),
    STATIC("Fon Rasm"),
    ANIMATED("Animatsiyali")
}

enum class AtmosphereType(val labelUz: String) {
    SNOW("Qor yog'ishi"),
    RAIN("Yomg'ir va sharshara"),
    LEAVES("Kuzgi yaproqlar"),
    PETALS("Gul barglari"),
    STARS("Yulduzli osmon"),
    MIST("Tog' tumani")
}

enum class ClickEffectType(val labelUz: String, val descUz: String) {
    RIPPLE_WAVE("Tabiiy to'lqin", "Suv va havo to'lqini halqasi"),
    SUNLIGHT_DUST("Yorug'lik zarralari", "Quyosh nuri zarralari porlaydi"),
    RAIN_DROPLETS("Yomg'ir tomchilari", "Shaffof suv tomchilari sachraydi"),
    LEAVES_PETALS("Yaproq va gullar", "Tabiiy barglar aylanib tushadi"),
    STARLIGHT("Yulduzcha", "Mayin tungi yulduz uchqunlari")
}

data class WallpaperItem(
    val id: Int,
    val indexInCategory: Int,
    val title: String,
    val subtitle: String,
    val category: WallpaperCategory,
    val atmosphere: AtmosphereType,
    val photoUrl: String,
    val primaryColor: Long,
    val secondaryColor: Long,
    val accentColor: Long,
    val isSnowy: Boolean,
    val speedMultiplier: Float,
    val seed: Int
)

enum class GalleryFilter(val labelUz: String) {
    ALL("Barchasi (300)"),
    LIVE("Jonli Fon (100)"),
    STATIC("Fon Rasm (100)"),
    ANIMATED("Animatsiya (100)"),
    SNOWY("Qorli Fonlar"),
    FAVORITES("Sevimlilar")
}
