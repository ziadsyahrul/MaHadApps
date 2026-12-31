package com.ziadsyahrul.mahadapps.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ziadsyahrul.mahadapps.R
import com.ziadsyahrul.mahadapps.data.Banner
import com.ziadsyahrul.mahadapps.ui.ContentViewModel
import com.ziadsyahrul.mahadapps.ui.components.StatusBarIcons
import com.ziadsyahrul.mahadapps.ui.dzikir.DzikirTime

@Composable
fun HomeScreen(
    viewModel: ContentViewModel<Banner>,
    onOpenBanner: (articleId: Int?) -> Unit,
    onOpenArticles: () -> Unit,
    onOpenDzikir: (DzikirTime) -> Unit,
    onOpenDoa: () -> Unit,
    onOpenHadits: () -> Unit
) {
    val banners by viewModel.items.collectAsStateWithLifecycle()

    StatusBarIcons(light = false)
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BannerSlider(banners, onOpenBanner)

        Column(
            Modifier
                .align(Alignment.Start)
                .padding(start = 20.dp, top = 16.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button, onClick = onOpenArticles)
                .padding(12.dp)
        ) {
            Text(stringResource(R.string.more_articles), style = MaterialTheme.typography.titleLarge)
            Box(Modifier.padding(top = 4.dp).size(width = 24.dp, height = 2.dp).background(Color.Black))
        }

        MenuRow {
            MenuItem(R.drawable.dzikir_pagi, stringResource(R.string.morning_dzikir), Modifier.weight(1f)) {
                onOpenDzikir(DzikirTime.Pagi)
            }
            MenuItem(R.drawable.dzikir_petang, stringResource(R.string.evening_dzikir), Modifier.weight(1f)) {
                onOpenDzikir(DzikirTime.Petang)
            }
        }
        // Nama file gambarnya memang tertukar: hadits.png adalah gambar menu Doa Harian.
        MenuRow {
            MenuItem(R.drawable.hadits, stringResource(R.string.daily_doa), Modifier.weight(1f), onOpenDoa)
            MenuItem(R.drawable.doa_harian, stringResource(R.string.hadits), Modifier.weight(1f), onOpenHadits)
        }
    }
}

@Composable
private fun MenuRow(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        content = content
    )
}

@Composable
private fun MenuItem(
    @DrawableRes image: Int,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Image(painterResource(image), contentDescription = null, Modifier.size(128.dp))
        Text(label, style = MaterialTheme.typography.titleMedium)
    }
}
