package io.music_assistant.client.auto

/**
 * The car title "marquee". Android Auto head units truncate the now-playing title; the host
 * has no scrolling API, and an app cannot draw on the media template. The only lever is the
 * session metadata: SharedMediaSessionManager republishes the title with a rotating window
 * (see its launchMarqueeWriter), and the host redraws the line on every change.
 *
 * Pure text logic without Android imports, so it unit-tests without Robolectric
 * (CarTitleMarqueeTest). The tunables live here, next to the code that interprets them.
 */

/** Rotate only when the host would truncate; a short title is published as-is. */
internal const val CAR_MARQUEE_MIN_CHARS = 24

/** Characters the window advances per refresh tick; with a 1500 ms interval this is a calm scroll. */
internal const val CAR_MARQUEE_STEP_CHARS = 3

/** Gap between the rotated tail and the restarted head. */
private const val CAR_MARQUEE_SEPARATOR = "  ·  "

/**
 * The combined title line: music note, track, person, artist. The emojis are the point of the
 * feature; if a head-unit font lacks a glyph, swap the two constants here in one place.
 */
internal fun carMarqueeText(title: String, artist: String): String = "🎵 $title 🧑 $artist"

/**
 * The window of [text] shown at rotation [step]: the tail first, then [CAR_MARQUEE_SEPARATOR],
 * then the head that already scrolled off. The host clips the line to its own width, so the
 * window's start position is what the user perceives as the scroll position. A step beyond the
 * text length wraps ([Int.mod]), which makes the rotation cyclic. Texts shorter than
 * [CAR_MARQUEE_MIN_CHARS] never rotate: the host shows them whole.
 */
internal fun carMarqueeWindow(text: String, step: Int): String {
    if (text.length < CAR_MARQUEE_MIN_CHARS) return text
    val rotation = step.mod(text.length)
    if (rotation == 0) return text
    return text.substring(rotation) + CAR_MARQUEE_SEPARATOR + text.substring(0, rotation)
}
