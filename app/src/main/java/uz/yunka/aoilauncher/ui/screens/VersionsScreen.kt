package uz.yunka.aoilauncher.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class VersionItem(val version: String, val loader: String, val note: String)

@Composable
fun VersionsScreen() {
    val versions = listOf(
        VersionItem("1.21.1", "Fabric", "Modlar uchun"),
        VersionItem("1.20.4", "Forge", "Klassik"),
        VersionItem("1.19.4", "Vanilla", "Barqaror"),
        VersionItem("1.21.4", "NeoForge", "Yangi")
    )
    var selected by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Versiyalar",
            fontSize = 22.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            itemsIndexed(versions) { index, item ->
                val isSelected = index == selected
                val fg = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                val sub = if (isSelected) Color.White.copy(alpha = 0.8f)
                else MaterialTheme.colorScheme.onSurfaceVariant

                Card(
                    onClick = { selected = index },
                    modifier = Modifier
                        .width(180.dp)
                        .height(200.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = item.loader, fontSize = 13.sp, color = sub)
                        Column {
                            Text(
                                text = item.version,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Medium,
                                color = fg
                            )
                            Text(text = item.note, fontSize = 13.sp, color = sub)
                        }
                    }
                }
            }
        }

        Text(
            text = "Tanlangan: ${versions[selected].version} · ${versions[selected].loader}",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
    }
}
