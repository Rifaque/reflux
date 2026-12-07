package dev.reflux.desktop

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * The Windows installer's pages (`packaging/windows/pages.iss`), read as text: what the compiled installer does is checked
 * in a Windows VM (VERIFICATION.md); this keeps the choices that matter from being undone unnoticed.
 */
class WindowsInstallerScriptTest {
    private val pages = File("packaging/windows/pages.iss").readText()

    /** B-154: over a newer Reflux, Enter cancels; Install anyway must be chosen. Everywhere else Enter goes on. */
    @Test
    fun overANewerReflux_CancelIsTheDefaultAndHasFocus() {
        val olderOnWelcome = "(CurPageID = wpWelcome) and (Mode = MODE_OLDER)"
        assertTrue("WizardForm.NextButton.Default := not ($olderOnWelcome);" in pages, "Next is not the default over a newer Reflux, and is everywhere else")
        assertTrue("WizardForm.CancelButton.Default := not WizardForm.NextButton.Default;" in pages, "Cancel is the default where Next is not")
        assertTrue("if $olderOnWelcome and not WizardSilent then WizardForm.ActiveControl := WizardForm.CancelButton;" in pages, "Cancel has focus there")
        assertTrue("WizardForm.NextButton.Caption := '&Install anyway';" in pages, "the way on is still offered, named for what it does")
    }
}
