package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MotionPhotosOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ClickEffectType
import com.example.data.GalleryFilter
import com.example.data.WallpaperCategory
import com.example.data.WallpaperItem
import com.example.ui.MainUiState
import com.example.ui.components.InteractiveWallpaperCanvas
import com.example.ui.theme.AeroSurface
import com.example.ui.theme.AuroraMint
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.SubtleBorder

@Composable
fun WallpaperGalleryScreen(
    state: MainUiState,
    onSelectFilter: (GalleryFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onWallpaperClick: (WallpaperItem) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onOpenActiveDesktop: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize().testTag("wallpaper_gallery_grid")
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            HeroBannerCard(
                activeWallpaper = state.selectedWallpaper,
                onOpenDesktop = onOpenActiveDesktop
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("300 ta fon ichidan qidirish (qor, tog', sharshara...)") },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = "Qidirish")
                },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Tozalash")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = AeroSurface,
                    unfocusedContainerColor = AeroSurface,
                    focusedBorderColor = FrostCyan,
                    unfocusedBorderColor = SubtleBorder
                ),
                modifier = Modifier.fillMaxWidth().testTag("search_wallpaper_input")
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(GalleryFilter.entries) { filter ->
                    val selected = state.activeFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectFilter(filter) },
                        label = { Text(filter.labelUz) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FrostCyan.copy(alpha = 0.22f),
                            selectedLabelColor = FrostCyan,
                            containerColor = AeroSurface
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = SubtleBorder,
                            selectedBorderColor = FrostCyan
                        ),
                        modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}")
                    )
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Topildi: ${state.filteredWallpapers.size} ta fon",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Bosish = Jonli ko'rish",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (state.filteredWallpapers.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = AeroSurface,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AcUnit,
                            contentDescription = null,
                            tint = FrostCyan,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Mos fon rasmi topilmadi",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Qidiruv so'zini o'zgartiring yoki barcha 300 ta fonga qayting",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(state.filteredWallpapers, key = { it.id }) { item ->
                WallpaperGridCard(
                    item = item,
                    isSelected = item.id == state.settings.selectedWallpaperId,
                    isFavorite = item.id in state.settings.favoriteIds,
                    onClick = { onWallpaperClick(item) },
                    onToggleFavorite = { onToggleFavorite(item.id) }
                )
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    activeWallpaper: WallpaperItem,
    onOpenDesktop: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, FrostCyan.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
            .clickable { onOpenDesktop() }
            .testTag("hero_banner_card")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_aurora_winter),
            contentDescription = "Jonli Fon bosh banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xDD070B14),
                            Color(0x990D1526),
                            Color(0x33070B14)
                        )
                    )
                )
        )
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = FrostCyan.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = "300 TA FON • WIN7 & ANDROID",
                        style = MaterialTheme.typography.labelSmall,
                        color = FrostCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Column {
                Text(
                    text = "Jonli Fon Studiyasi",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "100 Jonli • 100 Statik • 100 Animatsiya • Haqiqiy Manzara",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFE2E8F0)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Faol: ${activeWallpaper.title}  →",
                    style = MaterialTheme.typography.labelLarge,
                    color = AuroraMint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun WallpaperGridCard(
    item: WallpaperItem,
    isSelected: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val borderColor = if (isSelected) FrostCyan else SubtleBorder
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.76f)
            .clip(RoundedCornerShape(20.dp))
            .background(AeroSurface)
            .border(if (isSelected) 2.dp else 1.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .testTag("wallpaper_card_${item.id}")
    ) {
        InteractiveWallpaperCanvas(
            item = item,
            clickEffect = ClickEffectType.RIPPLE_WAVE,
            snowIntensity = 0.7f,
            animateContinuously = false,
            interactiveTouch = false,
            modifier = Modifier.fillMaxSize()
        )

        // Bottom readable scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            Color(0xDD070B14)
                        )
                    )
                )
        )

        // Top badges
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xAA070B14)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    val icon = when (item.category) {
                        WallpaperCategory.LIVE -> Icons.Rounded.AutoAwesome
                        WallpaperCategory.STATIC -> Icons.Rounded.Image
                        WallpaperCategory.ANIMATED -> Icons.Rounded.MotionPhotosOn
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = item.category.labelUz,
                        tint = Color(item.accentColor),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = item.category.labelUz,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Color.White
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (item.isSnowy) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xAA070B14))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AcUnit,
                            contentDescription = "Qorli fon",
                            tint = Color(0xFFE0F2FE),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xAA070B14))
                        .clickable { onToggleFavorite() }
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Sevimli",
                        tint = if (isFavorite) Color(0xFFFB7185) else Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        // Bottom info
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "#${item.id}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(item.accentColor),
                    fontWeight = FontWeight.Bold
                )
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Tanlangan",
                        tint = FrostCyan,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
