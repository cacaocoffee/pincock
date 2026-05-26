package com.kms.pincock.core.ui.component

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Vertical scroll container with horizontal gutters + bottom padding so the
 * floating [PincockBottomBar] doesn't overlap the last item.
 */
@Composable
fun ScreenBody(
    horizontalPadding: Dp = 20.dp,
    bottomPadding: Dp = 100.dp,
    scrollState: ScrollState = rememberScrollState(),
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(start = horizontalPadding, end = horizontalPadding, bottom = bottomPadding),
        content = content,
    )
}
