package com.mushinlab.launcher.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import com.mushinlab.launcher.core.ui.SingleLineText
import com.mushinlab.launcher.core.ui.pressable

internal fun linkSlot(
    style: TextStyle,
    color: Color,
    actions: State<HomeActions>,
): @Composable (HomeWidgetTile, Boolean) -> Unit = { tile, editing ->
    LinkTile(tile, style, color, editing) { actions.value.onOpenLink(tile.url) }
}

@Composable
private fun LinkTile(tile: HomeWidgetTile, style: TextStyle, color: Color, editing: Boolean, onOpen: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(GROUP_RADIUS))
            .background(color)
            .pressable(enabled = !editing, onClick = onOpen)
            .padding(horizontal = TILE_LABEL_PADDING / 2)
            .testTag("link_${tile.id}"),
        contentAlignment = Alignment.CenterStart,
    ) {
        SingleLineText(tile.label, style)
    }
}
