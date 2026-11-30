package com.example

import com.example.data.WallpaperCatalog
import com.example.data.WallpaperCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WallpaperCatalogTest {

    @Test
    fun `catalog contains exactly 300 wallpapers with 100 per category`() {
        val all = WallpaperCatalog.allWallpapers
        assertEquals(300, all.size)
        assertEquals(100, all.count { it.category == WallpaperCategory.LIVE })
        assertEquals(100, all.count { it.category == WallpaperCategory.STATIC })
        assertEquals(100, all.count { it.category == WallpaperCategory.ANIMATED })
        assertEquals(300, all.map { it.id }.toSet().size)
        assertTrue(all.any { it.isSnowy })
    }
}
