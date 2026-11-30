package uz.yunka.aoilauncher.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AboutScreen() {
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "🌸 Aoi Launcher", fontSize = 22.sp, fontWeight = FontWeight.Medium)
        Text(
            text = "📌 Versiya 0.14.0",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "⚠️ Rasmiy bo'lmagan o'zgartirilgan versiya",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = "⚠️ 非公式改変版です。",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "🤝 Hamkorlik", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text(
                    text = "👨‍💻 Yaratuvchi va hamkorlik: kazutoANV",
                    fontSize = 14.sp
                )
                Text(
                    text = "🧩 Asosiy loyiha: Zalith Launcher 2, muallif MovTery va hissa qo'shganlar (2025–2026).",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "📜 Litsenziya: GNU GPL v3. Manba kodi ochiq.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Button(
            onClick = { uriHandler.openUri("https://github.com/kazutoANV/AoiLauncher") },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(text = "🐙 GitHub loyihasi", fontSize = 15.sp)
        }

        Button(
            onClick = { uriHandler.openUri("https://github.com/ZalithLauncher/ZalithLauncher2") },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(text = "🌸 Zalith Launcher 2 (asosiy loyiha)", fontSize = 15.sp)
        }

        Button(
            onClick = { uriHandler.openUri("https://www.gnu.org/licenses/gpl-3.0.html") },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(text = "📜 GPL v3 litsenziyasi", fontSize = 15.sp)
        }
    }
}
