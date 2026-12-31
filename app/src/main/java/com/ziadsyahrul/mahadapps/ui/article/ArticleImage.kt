package com.ziadsyahrul.mahadapps.ui.article

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import com.ziadsyahrul.mahadapps.R
import com.ziadsyahrul.mahadapps.data.Article

private val BundledImages = mapOf(
    "img_article1" to R.drawable.img_article1,
    "img_article2" to R.drawable.img_article2,
    "img_article3" to R.drawable.img_article3,
    "img_article4" to R.drawable.img_article4,
    "img_article5" to R.drawable.img_article5,
    "img_article6" to R.drawable.img_article6,
    "img_article7" to R.drawable.img_article7,
    "img_article8" to R.drawable.img_article8,
    "img_article9" to R.drawable.img_article9,
    "img_article10" to R.drawable.img_article10
)

@Composable
fun ArticleImage(article: Article, modifier: Modifier = Modifier) {
    val broken = painterResource(R.drawable.ic_baseline_broken_image)
    val bundled = BundledImages[article.image]
    if (article.imageUrl != null) {
        AsyncImage(
            model = article.imageUrl,
            contentDescription = null,
            modifier = modifier,
            error = broken,
            contentScale = ContentScale.Crop
        )
    } else {
        Image(
            painter = if (bundled != null) painterResource(bundled) else broken,
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    }
}
