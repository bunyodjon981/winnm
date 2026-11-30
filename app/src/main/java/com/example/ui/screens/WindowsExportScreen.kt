package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AeroSurface
import com.example.ui.theme.AuroraMint
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.SubtleBorder

@Composable
fun WindowsExportScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize().testTag("windows_export_screen")
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = AeroSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, FrostCyan.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Computer, contentDescription = null, tint = FrostCyan, modifier = Modifier.size(30.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Windows 7 (32-bit x86) .EXE", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "GitHub Actions bilan avtomatik yig'ish tayyor",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AuroraMint
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Ushbu loyiha ZIP faylida Android ilovasidan tashqari to'liq Windows 7 32-bit kompyuter dasturi kodi (windows_app/) va GitHub Actions (.github/workflows/build_win7_x86.yml) ham tayyor qo'shilgan.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFE2E8F0)
                    )
                }
            }
        }

        item {
            StepCard(
                step = "1-qadam • ZIP faylni GitHub'ga yuklang",
                body = "AI Studio menyusidan loyihani ZIP qilib yuklab oling (yoki to'g'ridan-to'g'ri GitHub'ga push qiling). Loyiha ichida windows_app/ va .github/workflows/build_win7_x86.yml fayllari mavjud.",
                icon = Icons.Rounded.Code
            )
        }

        item {
            StepCard(
                step = "2-qadam • GitHub Actions avtomatik .EXE yasaydi",
                body = "GitHub repozitoriyangizda Actions bo'limiga kiring. 'Build Windows 7 32-bit EXE' ishga tushib, to'g'ridan-to'g'ri Win32 C++ (x86) orqali .NET Framework talab qilmaydigan JonliFon_Win7_32bit.exe faylini tayyorlaydi.",
                icon = Icons.Rounded.Download
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = AeroSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SubtleBorder, RoundedCornerShape(20.dp))
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("Windows 7 32-bit .EXE imkoniyatlari:", style = MaterialTheme.typography.titleMedium)
                    FeatureLine("300 ta haqiqiy realistik manzara (Wikimedia Commons'dan yuklangan)")
                    FeatureLine("Har bir manzaraga mos tabiiy animatsiyalar (neon chizmalarsiz)")
                    FeatureLine("Ikonkalar ustida va ekranda ortiqcha qorsiz — faqat fon ichida tabiiy qor")
                    FeatureLine("Sichqoncha bilan ekranga bosganda real vaqt animatsiyalari")
                    FeatureLine("Asl holiga qaytarish: ekrandagi barcha o'zgarishlarni tozalab oldingi fonni tiklash")
                    FeatureLine("Ilovani o'chirish: barcha fayl, ma'lumot va .exe ni avtomatik tozalash")
                }
            }
        }
    }
}

@Composable
private fun StepCard(
    step: String,
    body: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = AeroSurface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SubtleBorder, RoundedCornerShape(18.dp))
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(16.dp)
        ) {
            Icon(icon, contentDescription = null, tint = FrostCyan, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(step, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Spacer(modifier = Modifier.height(4.dp))
                Text(body, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFCBD5E1))
            }
        }
    }
}

@Composable
private fun FeatureLine(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = AuroraMint, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFE2E8F0))
    }
}
