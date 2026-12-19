package wiki.ecohub.ecoenchants.core.error

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class LoadReportTests {
    @Test
    fun summaryListsCounts() {
        val report = LoadReport()
        report.recordLoaded("enchantments", 3)
        report.recordSkip()

        assertEquals("Loaded 3 enchantments (1 skipped)", report.summary())
    }

    @Test
    fun resetForgetsEverything() {
        val report = LoadReport()
        report.recordLoaded("enchantments", 3)
        report.recordSkip()
        report.reset()

        assertEquals("Loaded nothing", report.summary())
    }
}
