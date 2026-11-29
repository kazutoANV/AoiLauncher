package uz.yunka.aoilauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.yunka.aoilauncher.ui.AppState
import uz.yunka.aoilauncher.ui.theme.paletteColor
import uz.yunka.aoilauncher.ui.theme.paletteNames

@Composable
fun ThemesScreen(state: AppState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Rang mavzusini tanlang",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        paletteNames.forEachIndexed { i, name ->
            val selected = i == state.palette
            Card(
                onClick = { state.updatePalette(i) },
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (selected) Modifier.border(2.dp, paletteColor(i), RoundedCornerShape(22.dp))
                        else Modifier
                    ),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(paletteColor(i))
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(text = name, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
