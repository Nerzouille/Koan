package dev.nerzouille.koan.widget

import dev.nerzouille.koan.widget.WidgetLayout.Look
import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetLayoutTest {
    private val full = Look(mic = true, scan = true, short = false)
    private val micOnly = Look(mic = true, scan = false, short = false)
    private val compact = Look(mic = false, scan = false, short = true)

    @Test
    fun fourColumnGrid() {
        assertEquals(compact, WidgetLayout.lookFor(185f, hasMic = true))
        assertEquals(micOnly, WidgetLayout.lookFor(278f, hasMic = true))
        assertEquals(full, WidgetLayout.lookFor(371f, hasMic = true))
    }

    @Test
    fun fiveColumnGrid() {
        assertEquals(compact, WidgetLayout.lookFor(157f, hasMic = true))
        assertEquals(micOnly, WidgetLayout.lookFor(235f, hasMic = true))
        assertEquals(full, WidgetLayout.lookFor(314f, hasMic = true))
        assertEquals(full, WidgetLayout.lookFor(393f, hasMic = true))
    }

    @Test
    fun noRecogniserNoMic() {
        assertEquals(Look(mic = false, scan = true, short = false), WidgetLayout.lookFor(371f, hasMic = false))
        assertEquals(Look(mic = false, scan = true, short = false), WidgetLayout.lookFor(278f, hasMic = false))
        assertEquals(compact, WidgetLayout.lookFor(185f, hasMic = false))
    }

    @Test
    fun eachBreakpointGivesItsLook() {
        assertEquals(listOf(compact, micOnly, full), WidgetLayout.breakpoints.map { WidgetLayout.lookFor(it, hasMic = true) })
    }
}
