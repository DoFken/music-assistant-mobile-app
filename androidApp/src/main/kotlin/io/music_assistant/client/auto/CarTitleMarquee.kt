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
 * The combined title line: [titlePrefix] + title + [artistPrefix] + artist.
 *
 * The prefixes are user-tunable settings, so no glyph (emoji or otherwise) is hard-coded here:
 * a head-unit font that lacks a glyph would render a box instead of the decoration. [artistPrefix]
 * doubles as the separator and falls back to a single space when empty, so the default line
 * reads "title artist". Any other spacing is exactly what the user typed — an empty [titlePrefix]
 * adds nothing and a non-empty [artistPrefix] is used verbatim, spaces included.
 */
internal fun carMarqueeText(
    title: String,
    artist: String,
    titlePrefix: String,
    artistPrefix: String,
): String = titlePrefix + title + (if (artistPrefix.isEmpty()) " " else artistPrefix) + artist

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
