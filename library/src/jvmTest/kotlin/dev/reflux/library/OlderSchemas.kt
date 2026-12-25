package dev.reflux.library

/** The shape before migration 11: nothing of the collections a server keeps (LIB-13). */
fun shapeBeforeServerCollections(execute: (String) -> Unit) {
    execute("DROP TABLE source_collection_item")
    execute("DROP TABLE source_collection")
}

/** The shape before migration 10: nothing of background monitoring (BG-01, NOTIF-05). */
fun shapeBeforeMonitoring(execute: (String) -> Unit) {
    shapeBeforeServerCollections(execute)
    for (table in listOf("monitor_event_key", "monitor_event", "monitor_known", "monitor_state")) execute("DROP TABLE $table")
}

/** The shape before migration 9: no queue, keepers or rules of downloads, no hidden sources, no guest, no chosen artwork. */
fun shapeBeforeDownloadRules(execute: (String) -> Unit) {
    shapeBeforeMonitoring(execute)
    execute("DROP TABLE download_keeper")
    execute("DROP TABLE download_rule")
    execute("DROP TABLE source_hidden")
    execute("DROP TABLE artwork_choice")
    for (column in listOf("queue_position", "automatic", "origin_size", "origin_modified_at", "attempts", "retry_at", "waiting", "private", "folder", "removal_due_at", "replacement_path")) {
        execute("ALTER TABLE download DROP COLUMN $column")
    }
    execute("ALTER TABLE profile DROP COLUMN is_guest")
    execute("ALTER TABLE profile DROP COLUMN manages")
    execute("ALTER TABLE source DROP COLUMN for_guests")
}

/** The shape before migration 8: no list of every library a version is in, and no date from its source. */
fun shapeBeforeEveryLibrary(execute: (String) -> Unit) {
    shapeBeforeDownloadRules(execute)
    execute("DROP TABLE version_section")
    execute("ALTER TABLE version DROP COLUMN source_added_at")
    execute("ALTER TABLE source DROP COLUMN left_out")
}

/**
 * The current schema taken back to the shape it had before migration 7 (profiles, M8), for the migration tests of
 * migration 7 and of the ones before it: the tables that profiles key by viewer are as they were, keyed by work, and
 * what migration 7 adds is gone. [execute] runs one statement.
 */
fun shapeBeforeProfiles(execute: (String) -> Unit) {
    shapeBeforeEveryLibrary(execute)
    execute("DROP TABLE profile")
    execute("DROP TABLE profile_setting")
    execute("DROP TABLE server_endpoint")
    execute("ALTER TABLE source DROP COLUMN endpoint_id")
    execute("ALTER TABLE source DROP COLUMN profile_id")
    execute("ALTER TABLE source DROP COLUMN sync_profile_id")
    execute("ALTER TABLE version DROP COLUMN visible")
    execute("ALTER TABLE download DROP COLUMN profile_id")
    execute("ALTER TABLE user_collection DROP COLUMN profile_id")
    execute("ALTER TABLE user_collection_item DROP COLUMN profile_id")
    execute("DROP TABLE watch_state")
    execute(
        "CREATE TABLE watch_state (item_id TEXT NOT NULL PRIMARY KEY, position_ms INTEGER NOT NULL, duration_ms INTEGER, " +
            "completed INTEGER NOT NULL, play_count INTEGER NOT NULL, last_played_at INTEGER, updated_at INTEGER, version_id TEXT, cut TEXT)",
    )
    execute("DROP TABLE watch_sync")
    execute(
        "CREATE TABLE watch_sync (source_id TEXT NOT NULL, path TEXT NOT NULL, played INTEGER NOT NULL, position_ms INTEGER NOT NULL, " +
            "last_played_at INTEGER, reconciled_at INTEGER NOT NULL, PRIMARY KEY (source_id, path))",
    )
    execute("DROP TABLE favorite")
    execute("CREATE TABLE favorite (item_id TEXT NOT NULL PRIMARY KEY, added_at INTEGER NOT NULL)")
    execute("DROP TABLE version_preference")
    execute("CREATE TABLE version_preference (item_id TEXT NOT NULL PRIMARY KEY, version_id TEXT NOT NULL)")
}
