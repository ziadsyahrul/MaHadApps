package com.ziadsyahrul.mahadapps.ui.dzikir

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ziadsyahrul.mahadapps.R
import com.ziadsyahrul.mahadapps.data.ContentCollection
import com.ziadsyahrul.mahadapps.data.Dzikir
import com.ziadsyahrul.mahadapps.ui.ContentViewModel
import com.ziadsyahrul.mahadapps.ui.components.BackButton
import com.ziadsyahrul.mahadapps.ui.components.StatusBarIcons
import com.ziadsyahrul.mahadapps.ui.theme.ArabicTextStyle
import com.ziadsyahrul.mahadapps.ui.theme.Navy
import com.ziadsyahrul.mahadapps.ui.theme.NightNavy
import com.ziadsyahrul.mahadapps.ui.theme.Teal

@Keep // Dipakai sebagai argumen navigasi, namanya tidak boleh diubah R8.
enum class DzikirTime(
    @param:StringRes val title: Int,
    @param:DrawableRes val image: Int,
    val color: Color,
    val collection: ContentCollection<Dzikir>
) {
    Pagi(R.string.morning_dzikir, R.drawable.dzikir_pagi_detail, Navy, ContentCollection.DzikirPagi),
    Petang(R.string.evening_dzikir, R.drawable.dzikir_petang_detail, NightNavy, ContentCollection.DzikirPetang)
}

@Composable
fun DzikirScreen(time: DzikirTime, viewModel: ContentViewModel<Dzikir>, onBack: () -> Unit) {
    val items by viewModel.items.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val headerGone by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }

    StatusBarIcons(light = true)
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                bottom = 24.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "header") { Header(time) }
            item(key = "basmalah") {
                Text(
                    stringResource(R.string.basmalah),
                    Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    style = ArabicTextStyle.copy(fontSize = 30.sp, textAlign = TextAlign.Center),
                    fontWeight = FontWeight.Bold
                )
            }
            items(items.orEmpty(), key = { it.id }) { DzikirCard(it) }
        }

        // Latar status bar dan judul tetap terbaca setelah gambar tergulir.
        AnimatedVisibility(headerGone, enter = fadeIn(), exit = fadeOut()) {
            Box(Modifier.fillMaxWidth().background(time.color).statusBarsPadding().height(56.dp))
        }
        Row(
            Modifier.statusBarsPadding().height(56.dp).padding(start = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BackButton(onBack, tint = Color.White)
            AnimatedVisibility(headerGone, enter = fadeIn(), exit = fadeOut()) {
                Text(
                    stringResource(time.title),
                    Modifier.padding(start = 8.dp),
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }
    }
}

@Composable
private fun Header(time: DzikirTime) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(time.color)
            .statusBarsPadding()
            .padding(start = 32.dp, top = 40.dp, end = 32.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            stringResource(time.title),
            Modifier.weight(1f).padding(bottom = 8.dp),
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium
        )
        Image(painterResource(time.image), contentDescription = null, Modifier.height(170.dp))
    }
}

@Composable
private fun DzikirCard(dzikir: Dzikir) {
    Card(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        SelectionContainer {
            Column(Modifier.padding(16.dp)) {
                Text(
                    stringResource(R.string.dzikir_title, dzikir.displayNumber, dzikir.title),
                    color = NightNavy,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    dzikir.count,
                    Modifier.padding(top = 4.dp),
                    color = Teal,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    dzikir.arabic,
                    Modifier.fillMaxWidth().padding(top = 16.dp),
                    style = ArabicTextStyle
                )
                Text(
                    dzikir.latin,
                    Modifier.padding(top = 16.dp),
                    fontStyle = FontStyle.Italic,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    dzikir.translation,
                    Modifier.padding(top = 12.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    stringResource(R.string.dzikir_benefit),
                    Modifier.padding(top = 16.dp),
                    color = NightNavy,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    dzikir.benefit,
                    Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    dzikir.source,
                    Modifier.padding(top = 12.dp),
                    color = NightNavy,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
