package com.ziadsyahrul.mahadapps.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.ziadsyahrul.mahadapps.R
import com.ziadsyahrul.mahadapps.data.Banner
import kotlinx.coroutines.delay

private const val SLIDE_DURATION_MS = 3_000L

private val BundledBanners = listOf(R.drawable.fix1, R.drawable.fix2, R.drawable.fix3, R.drawable.fix4)

/** Memakai gambar bawaan aplikasi jika belum ada banner dari server. */
@Composable
fun BannerSlider(banners: List<Banner>?, onOpen: (articleId: Int?) -> Unit) {
    val count = banners?.size?.takeIf { it > 0 } ?: BundledBanners.size
    val pager = rememberPagerState { count }
    val dragged by pager.interactionSource.collectIsDraggedAsState()

    // Dimulai ulang setiap halaman berganti, dan berhenti selama digeser jari.
    LaunchedEffect(pager.settledPage, dragged, count) {
        if (dragged || count < 2) return@LaunchedEffect
        delay(SLIDE_DURATION_MS)
        pager.animateScrollToPage((pager.settledPage + 1) % count)
    }

    Box(Modifier.widthIn(max = 600.dp)) {
        HorizontalPager(pager, Modifier.fillMaxWidth()) { page ->
            val banner = banners?.getOrNull(page)
            val modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth()
                .aspectRatio(370f / 266f)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClickLabel = stringResource(R.string.open_banner)) { onOpen(banner?.articleId) }
            when {
                // Kosong sebentar selama dimuat, supaya gambar bawaan tidak berkedip.
                banners == null -> Box(modifier)
                banner != null -> AsyncImage(
                    model = banner.imageUrl,
                    contentDescription = null,
                    modifier = modifier,
                    error = painterResource(R.drawable.ic_baseline_broken_image),
                    contentScale = ContentScale.Crop
                )
                else -> Image(
                    painterResource(BundledBanners[page % BundledBanners.size]),
                    contentDescription = null,
                    modifier = modifier,
                    contentScale = ContentScale.Crop
                )
            }
        }
        Row(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(count) { page ->
                val color = if (page == pager.currentPage) Color.White else Color.White.copy(alpha = 0.5f)
                Box(Modifier.size(8.dp).clip(CircleShape).background(color))
            }
        }
    }
}
