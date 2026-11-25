package moe.misakachan.chapssalddeok.presentation.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class SampleSessionTest {
    @Test fun openingAnOlderResultDoesNotChangeLatestResult() {
        val session = SampleSession()
        val latest = session.latestResult
        val older = session.result("s2")!!
        assertEquals(52, older.report.overallScore)
        assertFalse(older.report.pass)
        assertEquals(latest, session.latestResult)
        assertNull(session.result("missing"))
    }
}
