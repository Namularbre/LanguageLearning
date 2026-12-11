package com.sazerat.languagelearning.feature.reading.library

import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.sazerat.languagelearning.core.domain.model.CefrLevel
import com.sazerat.languagelearning.core.ui.component.LevelTile

/**
 * The picture on the left of a text in the Library (M2: network images with Coil).
 *
 * - The text has a cover (`coverUrl` in the pack): Coil downloads it in the background and shows it.
 *   While it loads, and if it fails (no network, wrong address), a plain square of [color] is shown.
 *   Coil keeps the images in a cache on the phone, so a cover seen once also shows offline.
 * - No cover (e.g. packs bundled in the APK, before the first sync): the level tile, as before.
 */
@Composable
internal fun TextCover(coverUrl: String?, level: CefrLevel, color: Color) {
    if (coverUrl == null) {
        LevelTile(level, color)
        return
    }
    AsyncImage(
        model = coverUrl,
        // Decorative: the title next to it already says what the text is about.
        contentDescription = null,
        placeholder = ColorPainter(color),
        error = ColorPainter(color),
        // Fills the square and cuts what goes beyond (like CSS `object-fit: cover`).
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(52.dp).clip(MaterialTheme.shapes.medium),
    )
}
