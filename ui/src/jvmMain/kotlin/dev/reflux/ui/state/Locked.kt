package dev.reflux.ui.state

internal actual inline fun <T> locked(lock: Any, block: () -> T): T = synchronized(lock, block)
