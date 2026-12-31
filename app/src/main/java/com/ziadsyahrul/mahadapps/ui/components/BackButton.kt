package com.ziadsyahrul.mahadapps.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.dropUnlessResumed
import com.ziadsyahrul.mahadapps.R

@Composable
fun BackButton(onClick: () -> Unit, tint: Color = LocalContentColor.current) {
    // dropUnlessResumed: ketukan ganda tidak menutup dua layar sekaligus.
    IconButton(onClick = dropUnlessResumed(block = onClick)) {
        Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.back), tint = tint)
    }
}
