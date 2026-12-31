package com.ziadsyahrul.mahadapps.ui.reading

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ziadsyahrul.mahadapps.R
import com.ziadsyahrul.mahadapps.ui.components.BackButton
import com.ziadsyahrul.mahadapps.ui.components.StatusBarIcons
import com.ziadsyahrul.mahadapps.ui.theme.ArabicTextStyle
import com.ziadsyahrul.mahadapps.ui.theme.Navy

/** Satu bacaan di daftar Doa atau Hadits. */
data class Reading(
    val id: Int,
    val number: Int,
    val title: String,
    val arabic: String,
    val latin: String?,
    val translation: String
)

/** Kerangka layar Doa dan Hadits: judul, bagian [header], lalu daftar bacaan di panel biru tua. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingScreen(
    title: String,
    readings: List<Reading>?,
    onBack: () -> Unit,
    emptyText: String? = null,
    header: @Composable () -> Unit = {}
) {
    StatusBarIcons(light = false)
    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
                navigationIcon = { BackButton(onBack) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { insets ->
        Column(Modifier.padding(top = insets.calculateTopPadding())) {
            header()
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .background(Navy)
            ) {
                if (readings != null && readings.isEmpty() && emptyText != null) {
                    Text(
                        emptyText,
                        Modifier.align(Alignment.TopCenter).padding(top = 48.dp),
                        color = Color.White
                    )
                }
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 14.dp,
                        top = 24.dp,
                        end = 14.dp,
                        bottom = 24.dp + insets.calculateBottomPadding()
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(readings.orEmpty(), key = { it.id }) { ReadingCard(it) }
                }
            }
        }
    }
}

@Composable
private fun ReadingCard(reading: Reading) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, label = "panah")

    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            Modifier
                .clickable { expanded = !expanded }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Navy),
                contentAlignment = Alignment.Center
            ) {
                Text(reading.number.toString(), color = Color.White, fontWeight = FontWeight.Bold)
            }
            Text(
                reading.title,
                Modifier.weight(1f),
                color = Navy,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyLarge
            )
            Icon(
                painterResource(R.drawable.ic_expand_more),
                contentDescription = null,
                Modifier.rotate(rotation),
                tint = Navy
            )
        }
        AnimatedVisibility(expanded) {
            SelectionContainer {
                Column(
                    Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(reading.arabic, Modifier.fillMaxWidth(), style = ArabicTextStyle)
                    reading.latin?.let { Text(it, fontStyle = FontStyle.Italic) }
                    Text(reading.translation, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
