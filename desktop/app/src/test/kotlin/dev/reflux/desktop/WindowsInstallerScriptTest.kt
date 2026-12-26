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

    /** B-308: the command reads the report while Setup writes it. Neither may be stopped, or lose a line, by the other having the file. */
    @Test
    fun theReportIsWrittenAndReadThoughTheOtherHasTheFile() {
        val setup = File("packaging/windows/install.iss").readText().substringAfter("procedure Report(").substringBefore("\nend;")
        assertTrue("for Attempt := 1 to 80 do begin" in setup && "then exit;" in setup && "Sleep(25);" in setup, "Setup tries a line again")
        val command = File("../../tools/install/install.ps1").readText()
        assertTrue("if (-not \$last) { return }" in command, "a file that is refused while Setup runs stops nothing")
        assertTrue("Read-Report \$ended" in command, "what Setup said last is read once it has ended")
    }

    /** What the website's command asks Setup for is what Setup knows, and both read Windows' entry for the uninstaller, which has /LOG after its path. */
    @Test
    fun theCommandAndSetupSpeakOfTheSameOperations() {
        val setup = File("packaging/windows/install.iss").readText()
        val command = File("../../tools/install/install.ps1").readText()
        for (task in listOf("install", "update", "repair", "reinstall")) {
            assertTrue("(Operation <> '$task')" in setup, "Setup knows $task")
            assertTrue("$task = 'I" in command || "$task = 'U" in command || "$task = 'R" in command, "the command runs $task")
        }
        for (name in listOf("state", "version", "installed", "folder", "wrong", "progress", "problem", "done")) {
            assertTrue("Report('$name'," in setup || "Report('$name'," in pages, "Setup reports $name")
        }
        assertTrue("Copy(Result, 1, Pos('\"', Result) - 1)" in setup)
        assertTrue("-replace '^\"([^\"]*)\".*$', '\$1'" in command)
        for (button in listOf("&Repair", "Rein&stall", "U&ninstall")) assertTrue("NewButton('$button'" in pages, button)
    }
}
