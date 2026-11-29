package uz.yunka.aoilauncher.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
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
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Aoi Launcher", fontSize = 22.sp, fontWeight = FontWeight.Medium)
        Text(
            text = "Versiya 0.4.0",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = "Yaratuvchi: kazutoANV", fontSize = 14.sp)
        Text(text = "Litsenziya: GNU GPL v3. Manba kodi ochiq.", fontSize = 14.sp)

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { uriHandler.openUri("https://github.com/kazutoANV/AoiLauncher") },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(text = "GitHub loyihasi", fontSize = 15.sp)
        }

        Button(
            onClick = { uriHandler.openUri("https://www.gnu.org/licenses/gpl-3.0.html") },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(text = "GPL v3 litsenziyasi", fontSize = 15.sp)
        }
    }
}
