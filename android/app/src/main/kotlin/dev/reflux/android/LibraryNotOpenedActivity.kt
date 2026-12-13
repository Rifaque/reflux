package dev.reflux.android

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle

/**
 * Says why the library was not opened (UPD-09): there was no room for the copy made before its format changes, the copy was
 * damaged, or a newer Reflux wrote it. In the system's own dialog, since Reflux's interface needs the library it could not open.
 */
class LibraryNotOpenedActivity : Activity() {
    private var dialog: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dialog = AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Your library was not opened")
            .setMessage(intent.getStringExtra(WHY))
            .setPositiveButton("Try again") { _, _ ->
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
            .setNegativeButton("Close") { _, _ -> finish() }
            .setOnCancelListener { finish() }
            .show()
    }

    override fun onDestroy() {
        dialog?.dismiss()
        super.onDestroy()
    }

    companion object {
        private const val WHY = "why"

        fun saying(context: Context, why: String): Intent = Intent(context, LibraryNotOpenedActivity::class.java).putExtra(WHY, why)
    }
}
