package com.ziadsyahrul.mahadapps.ui.reading

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ziadsyahrul.mahadapps.R
import com.ziadsyahrul.mahadapps.data.Hadits
import com.ziadsyahrul.mahadapps.ui.ContentViewModel

@Composable
fun HaditsScreen(viewModel: ContentViewModel<Hadits>, onBack: () -> Unit) {
    val items by viewModel.items.collectAsStateWithLifecycle()

    ReadingScreen(
        title = stringResource(R.string.hadits),
        readings = items?.map {
            Reading(it.id, it.displayNumber, it.title, it.arabic, latin = null, it.translation)
        },
        onBack = onBack
    )
}
