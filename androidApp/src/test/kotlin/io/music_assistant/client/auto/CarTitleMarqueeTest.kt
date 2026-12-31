package io.music_assistant.client.auto

import org.junit.Assert.assertEquals
import org.junit.Test

class CarTitleMarqueeTest {
    private val shortText = carMarqueeText("Song", "Artist", titlePrefix = "", artistPrefix = "")

    private val longText =
        carMarqueeText(
            "A Very Long Track Title Indeed",
            "A Very Long Artist Name Indeed",
            titlePrefix = "",
            artistPrefix = "",
        )

    @Test
    fun `empty prefixes produce title, one space and artist without emoji`() {
        assertEquals("Song Artist", shortText)
    }

    @Test
    fun `prefixes are used verbatim including the spacing the user typed`() {
        assertEquals(
            "|T: Song|A: Artist",
            carMarqueeText("Song", "Artist", titlePrefix = "|T: ", artistPrefix = "|A: "),
        )
        assertEquals(
            "|T:Song|A:Artist",
            carMarqueeText("Song", "Artist", titlePrefix = "|T:", artistPrefix = "|A:"),
        )
    }

    @Test
    fun `empty artist prefix falls back to a single space as separator`() {
        assertEquals(
            "|T: Song Artist",
            carMarqueeText("Song", "Artist", titlePrefix = "|T: ", artistPrefix = ""),
        )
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
