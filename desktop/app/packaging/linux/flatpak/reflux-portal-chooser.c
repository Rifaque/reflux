/*
 * The folder dialog of Reflux's Flatpak, installed as /app/bin/zenity. Reflux asks `zenity` for a folder (FolderPicker.kt);
 * inside the sandbox this answers that one request through the desktop's FileChooser portal, so the folder chosen becomes
 * readable to Reflux without a permission for the whole home folder. It is not zenity and does nothing else.
 *
 * As zenity does: prints the folder and exits 0; exits 1 when the person cancels; exits 2 when no dialog could be shown,
 * upon which Reflux falls back to its own chooser.
 */
#include <gio/gio.h>
#include <string.h>

static int status = 2;
static GMainLoop *loop;

static void answered(GDBusConnection *bus, const gchar *sender, const gchar *path, const gchar *iface, const gchar *signal,
                     GVariant *parameters, gpointer data) {
    guint32 response = 2;
    GVariant *results = NULL;
    g_variant_get(parameters, "(u@a{sv})", &response, &results);
    if (response == 0) {
        const gchar **uris = NULL;
        if (g_variant_lookup(results, "uris", "^a&s", &uris) && uris[0] != NULL) {
            gchar *folder = g_filename_from_uri(uris[0], NULL, NULL);
            if (folder != NULL) {
                g_print("%s\n", folder);
                status = 0;
                g_free(folder);
            }
        }
        g_free(uris);
    } else if (response == 1) {
        status = 1;
    }
    g_variant_unref(results);
    g_main_loop_quit(loop);
}

int main(int argc, char **argv) {
    const char *title = "Choose a folder";
    gboolean selection = FALSE, directory = FALSE;
    for (int i = 1; i < argc; i++) {
        if (strcmp(argv[i], "--file-selection") == 0) selection = TRUE;
        else if (strcmp(argv[i], "--directory") == 0) directory = TRUE;
        else if (g_str_has_prefix(argv[i], "--title=")) title = argv[i] + strlen("--title=");
    }
    if (!selection || !directory) return 2;

    GError *error = NULL;
    GDBusConnection *bus = g_bus_get_sync(G_BUS_TYPE_SESSION, NULL, &error);
    if (bus == NULL) return 2;

    /* The request's object path is fixed by this connection's name and the token, so it is listened to before the call. */
    gchar *token = g_strdup_printf("reflux%u", g_random_int());
    gchar *name = g_strdup(g_dbus_connection_get_unique_name(bus) + 1);
    g_strdelimit(name, ".", '_');
    gchar *request = g_strdup_printf("/org/freedesktop/portal/desktop/request/%s/%s", name, token);
    g_dbus_connection_signal_subscribe(bus, "org.freedesktop.portal.Desktop", "org.freedesktop.portal.Request", "Response",
                                       request, NULL, G_DBUS_SIGNAL_FLAGS_NONE, answered, NULL, NULL);

    GVariantBuilder options;
    g_variant_builder_init(&options, G_VARIANT_TYPE_VARDICT);
    g_variant_builder_add(&options, "{sv}", "handle_token", g_variant_new_string(token));
    g_variant_builder_add(&options, "{sv}", "directory", g_variant_new_boolean(TRUE));
    g_variant_builder_add(&options, "{sv}", "modal", g_variant_new_boolean(TRUE));
    GVariant *reply = g_dbus_connection_call_sync(bus, "org.freedesktop.portal.Desktop", "/org/freedesktop/portal/desktop",
                                                  "org.freedesktop.portal.FileChooser", "OpenFile",
                                                  g_variant_new("(ssa{sv})", "", title, &options), G_VARIANT_TYPE("(o)"),
                                                  G_DBUS_CALL_FLAGS_NONE, -1, NULL, &error);
    if (reply == NULL) return 2;
    g_variant_unref(reply);

    loop = g_main_loop_new(NULL, FALSE);
    g_main_loop_run(loop);
    return status;
}
