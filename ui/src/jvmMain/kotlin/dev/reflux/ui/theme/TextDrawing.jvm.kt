@file:OptIn(ExperimentalTextApi::class)

package dev.reflux.ui.theme

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.FontHinting
import androidx.compose.ui.text.FontRasterizationSettings
import androidx.compose.ui.text.PlatformParagraphStyle
import androidx.compose.ui.text.PlatformTextStyle

/**
 * On Windows the toolkit asks for hinted text, and Windows then smooths letters only from side to side at the sizes most of the interface
 * is set in: curves end in flat steps at their tops and feet, and only larger titles are smooth (B-352). Without hinting they are
 * smoothed both ways at every size. Linux's own fitting smooths both ways already and is left alone.
 */
internal actual val platformTextStyle: PlatformTextStyle? =
    if (!System.getProperty("os.name").orEmpty().startsWith("Windows")) null
    else PlatformTextStyle(
        null,
        PlatformParagraphStyle(
            FontRasterizationSettings.PlatformDefault.let { usual -> FontRasterizationSettings(usual.smoothing, FontHinting.None, usual.subpixelPositioning, usual.autoHintingForced) },
        ),
    )
