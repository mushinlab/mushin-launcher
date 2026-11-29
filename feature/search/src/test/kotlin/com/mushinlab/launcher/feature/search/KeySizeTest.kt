package com.mushinlab.launcher.feature.search

import com.google.common.truth.Truth.assertThat
import com.mushinlab.launcher.core.search.KeyboardLayouts
import org.junit.Test

class KeySizeTest {
    @Test
    fun AC_75_1_rowsAreSeparatedByTheRowGapAndKeysByTheSideGapWithCentersUnchanged() {
        val spaced = KeyboardGeometry.compute(KeyboardLayouts.EN, WIDTH, ROW, PADDING, GAP, ROW_GAP)
        val tight = KeyboardGeometry.compute(KeyboardLayouts.EN, WIDTH, ROW, PADDING, GAP)
        val q = spaced.single { it.spec.char == 'q' }.rect
        val w = spaced.single { it.spec.char == 'w' }.rect
        val a = spaced.single { it.spec.char == 'a' }.rect
        assertThat(q.height).isWithin(TOLERANCE).of(ROW - ROW_GAP)
        assertThat(a.top - q.bottom).isWithin(TOLERANCE).of(ROW_GAP)
        assertThat(w.left - q.right).isWithin(TOLERANCE).of(GAP)
        spaced.zip(tight).forEach { (s, t) ->
            assertThat(s.rect.center.x).isWithin(TOLERANCE).of(t.rect.center.x)
            assertThat(s.rect.center.y).isWithin(TOLERANCE).of(t.rect.center.y)
        }
    }

    private companion object {
        const val WIDTH = 1080f
        const val ROW = 174f
        const val PADDING = 10f
        const val GAP = 10f
        const val ROW_GAP = 36f
        const val TOLERANCE = 0.01f
    }
}
