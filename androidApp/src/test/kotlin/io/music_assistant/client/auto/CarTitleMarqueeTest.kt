package io.music_assistant.client.auto

import org.junit.Assert.assertEquals
import org.junit.Test

class CarTitleMarqueeTest {
    private val shortText = carMarqueeText("Song", "Artist")

    private val longText =
        carMarqueeText("A Very Long Track Title Indeed", "A Very Long Artist Name Indeed")

    @Test
    fun `combined title carries note emoji, title, person emoji and artist`() {
        assertEquals("🎵 Song 🧑 Artist", shortText)
    }

    @Test
    fun `short combined titles never rotate`() {
        assertEquals(shortText, carMarqueeWindow(shortText, step = 0))
        assertEquals(shortText, carMarqueeWindow(shortText, step = 999))
    }

    @Test
    fun `long titles rotate with the tail first and the head after the separator`() {
        assertEquals(longText, carMarqueeWindow(longText, step = 0))
        val step = CAR_MARQUEE_STEP_CHARS
        assertEquals(
            longText.substring(step) + "  ·  " + longText.substring(0, step),
            carMarqueeWindow(longText, step),
        )
    }

    @Test
    fun `rotation is cyclic and a full wrap lands on the static title`() {
        assertEquals(carMarqueeWindow(longText, 2), carMarqueeWindow(longText, longText.length + 2))
        assertEquals(longText, carMarqueeWindow(longText, longText.length * 2))
    }
}
