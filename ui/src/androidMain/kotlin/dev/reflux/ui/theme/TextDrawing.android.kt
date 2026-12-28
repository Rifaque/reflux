package dev.reflux.ui.theme

import androidx.compose.ui.text.PlatformTextStyle

/** Android smooths text both ways and does not fit it to the pixels. */
internal actual val platformTextStyle: PlatformTextStyle? = null
