package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ClickEffectType
import com.example.data.WallpaperCategory
import com.example.data.WallpaperItem
import com.example.ui.MainUiState
import com.example.ui.components.InteractiveWallpaperCanvas
import com.example.ui.theme.AeroSurface
import com.example.ui.theme.AuroraMint
import com.example.ui.theme.CoralRose
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.SubtleBorder

@Composable
fun InteractiveDesktopScreen(
    state: MainUiState,
    onSelectClickEffect: (ClickEffectType) -> Unit,
    onChangeSnowIntensity: (Float) -> Unit,
    onChangeSnowSpeed: (Float) -> Unit,
    onApplyStatic: (WallpaperItem) -> Unit,
    onApplyLive: (WallpaperItem) -> Unit,
    onRestoreDefaults: () -> Unit,
    onUninstallApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val active = state.selectedWallpaper
    var tapCount by remember { mutableIntStateOf(0) }
    var showControls by remember { mutableStateOf(true) }
    var confirmUninstall by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize().testTag("interactive_desktop_screen")) {
        InteractiveWallpaperCanvas(
            item = active,
            clickEffect = state.settings.clickEffect,
            snowIntensity = state.settings.snowIntensity,
            snowSpeed = state.settings.snowSpeed,
            animateContinuously = true,
            interactiveTouch = true,
            onBackgroundTap = { tapCount++ },
            modifier = Modifier.fillMaxSize()
        )

        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xAA070B14),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, FrostCyan.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = active.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = AuroraMint,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Ekranga bosing ($tapCount) • ${state.settings.clickEffect.labelUz}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFCBD5E1),
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = FrostCyan.copy(alpha = 0.2f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showControls = !showControls }
                            .testTag("toggle_desktop_controls")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = "Sozlamalar", tint = FrostCyan, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (showControls) "Yashirish" else "Boshqaruv",
                                style = MaterialTheme.typography.labelLarge,
                                color = FrostCyan
                            )
                        }
                    }
                }
            }

            if (showControls) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xD40A1120),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SubtleBorder, RoundedCornerShape(20.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        if (active.category != WallpaperCategory.STATIC) {
                            Text(
                                text = "Tabiiy animatsiya (${active.atmosphere.labelUz}) zichligi va tezligi:",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF94A3B8)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Slider(
                                    value = state.settings.snowIntensity,
                                    onValueChange = onChangeSnowIntensity,
                                    valueRange = 0.25f..1.4f,
                                    colors = SliderDefaults.colors(thumbColor = FrostCyan, activeTrackColor = FrostCyan),
                                    modifier = Modifier.weight(1f)
                                )
                                Slider(
                                    value = state.settings.snowSpeed,
                                    onValueChange = onChangeSnowSpeed,
                                    valueRange = 0.6f..2.3f,
                                    colors = SliderDefaults.colors(thumbColor = AuroraMint, activeTrackColor = AuroraMint),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Text(
                            text = "Bosish animatsiyasi:",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF94A3B8)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ClickEffectType.entries) { eff ->
                                val selected = state.settings.clickEffect == eff
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectClickEffect(eff) },
                                    label = { Text(eff.labelUz) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = FrostCyan.copy(alpha = 0.25f),
                                        selectedLabelColor = FrostCyan,
                                        containerColor = AeroSurface
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { onApplyStatic(active) },
                                colors = ButtonDefaults.buttonColors(containerColor = AeroSurface, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Statik fon")
                            }
                            Button(
                                onClick = { onApplyLive(active) },
                                colors = ButtonDefaults.buttonColors(containerColor = FrostCyan, contentColor = Color(0xFF070B14)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Jonli fon")
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = onRestoreDefaults,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("restore_defaults_button")
                            ) {
                                Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = AuroraMint, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Asl holiga", color = AuroraMint)
                            }
                            OutlinedButton(
                                onClick = { confirmUninstall = true },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("uninstall_app_button")
                            ) {
                                Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = CoralRose, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("O'chirish", color = CoralRose)
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmUninstall) {
        AlertDialog(
            onDismissRequest = { confirmUninstall = false },
            containerColor = Color(0xFF0D1526),
            title = { Text("Ilovani butunlay o'chirish") },
            text = { Text("Ilova ekranga qo'shgan barcha o'zgarishlar o'chiriladi, oldingi tizim foni qaytariladi va ilovani o'chirish oynasi ochiladi.") },
            confirmButton = {
                Button(
                    onClick = {
                        confirmUninstall = false
                        onUninstallApp()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralRose, contentColor = Color.White)
                ) {
                    Text("O'chirish")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmUninstall = false }) {
                    Text("Bekor qilish")
                }
            }
        )
    }
}
