package dev.reflux.core.diagnostics

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class StartTraceTest {
    @AfterTest
    fun quiet() = StartTrace.follow(null)

    @Test
    fun theStepsAreSaidOnceHomeIsThereAndLaterOnesAsTheyCome() {
        var now = 1_000L
        val said = mutableListOf<String>()
        StartTrace.follow(StartLog(zero = 900, now = { now }, guard = { it() }, say = said::add))
        StartTrace.mark("main")
        now = 1_250
        StartTrace.mark("library open")
        assertEquals(emptyList(), said, "nothing is said before there is something to use")
        now = 1_900
        StartTrace.usable("home")
        assertEquals(listOf("main=100 library_open=350 home=1000"), said)
        now = 2_400
        StartTrace.mark("source answered")
        StartTrace.usable("home")
        assertEquals(listOf("later source_answered=1500", "later home=1500"), said.drop(1))
    }

    @Test
    fun nobodyListensUnlessAsked() {
        StartTrace.mark("main")
        StartTrace.usable("home")
    }
}
