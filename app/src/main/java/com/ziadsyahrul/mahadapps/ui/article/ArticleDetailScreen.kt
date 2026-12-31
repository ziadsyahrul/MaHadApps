package com.ziadsyahrul.mahadapps.ui.article

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ziadsyahrul.mahadapps.R
import com.ziadsyahrul.mahadapps.data.Article
import com.ziadsyahrul.mahadapps.ui.components.BackButton
import com.ziadsyahrul.mahadapps.ui.components.StatusBarIcons
import com.ziadsyahrul.mahadapps.ui.theme.Navy

@Composable
fun ArticleDetailScreen(viewModel: ArticleDetailViewModel, onBack: () -> Unit, onNotFound: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    StatusBarIcons(light = true)
    Column(Modifier.fillMaxSize().background(Navy).statusBarsPadding()) {
        Box(Modifier.padding(4.dp)) { BackButton(onBack, tint = Color.White) }
        when (val current = state) {
            ArticleDetailState.Loading -> Unit
            // Artikel sudah tidak ada, misalnya dihapus di server.
            ArticleDetailState.NotFound -> LaunchedEffect(Unit) { onNotFound() }
            is ArticleDetailState.Loaded -> ArticleContent(current.article)
        }
    }
}

@Composable
private fun ArticleContent(article: Article) {
    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
    ) {
        ArticleImage(
            article,
            Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(12.dp))
        )
        SelectionContainer {
            Column {
                Text(
                    article.title,
                    Modifier.padding(vertical = 20.dp),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineSmall
                )
                // Arah tiap paragraf mengikuti isinya, jadi kutipan Arab tampil dari kanan.
                Text(
                    article.body,
                    Modifier.fillMaxWidth(),
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 17.sp,
                        lineHeight = 28.sp,
                        textDirection = TextDirection.Content
                    )
                )
                ArticleSource(article)
            }
        }
    }
}

@Composable
private fun ArticleSource(article: Article) {
    val url = article.sourceUrl?.takeIf { it.isNotBlank() }
    val name = article.sourceName?.takeIf { it.isNotBlank() } ?: url ?: return
    val label = stringResource(R.string.source)
    Text(
        buildAnnotatedString {
            append("$label: ")
            if (url != null && (url.startsWith("https://") || url.startsWith("http://"))) {
                val style = TextLinkStyles(SpanStyle(textDecoration = TextDecoration.Underline))
                withLink(LinkAnnotation.Url(url, style)) { append(name) }
            } else {
                append(name)
            }
        },
        Modifier.padding(top = 24.dp),
        color = Color.White,
        style = MaterialTheme.typography.bodyMedium
    )
}
