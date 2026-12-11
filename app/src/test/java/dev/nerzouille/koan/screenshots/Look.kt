package dev.nerzouille.koan.screenshots

/** The looks every golden image is taken in (Private only where its palette changes the part). */
enum class Look(val dark: Boolean, val private: Boolean) {
    Light(false, false),
    Dark(true, false),
    PrivateLight(false, true),
    PrivateDark(true, true),
}

val LightDark = listOf(Look.Light, Look.Dark)
