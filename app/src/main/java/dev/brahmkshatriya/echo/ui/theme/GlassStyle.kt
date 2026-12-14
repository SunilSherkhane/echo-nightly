package dev.brahmkshatriya.echo.ui.theme

import dev.brahmkshatriya.echo.R

/**
 * Glass style variants for the frosted/liquid glass design language.
 * Each variant controls the visual character of glass surfaces and the liquid backdrop.
 */
enum class GlassStyle(
    /** Entry value stored in preferences. */
    val entryValue: String,
    /** User-visible title. */
    val titleRes: Int,
    /** User-visible description. */
    val descriptionRes: Int,
) {
    /** Soft blur under a light film. */
    Frosted("frosted", R.string.glass_style_frosted, R.string.glass_style_frosted_desc),
    /** Thin glass that lets most of the colour through. */
    Clear("clear", R.string.glass_style_clear, R.string.glass_style_clear_desc),
    /** Thick, milky glass that hides what's behind it. */
    HeavyFrost("heavy_frost", R.string.glass_style_heavy_frost, R.string.glass_style_heavy_frost_desc),
    /** Glass washed with your accent colour. */
    Tinted("tinted", R.string.glass_style_tinted, R.string.glass_style_tinted_desc),
    /** Dark smoked glass with deep contrast. */
    Smoke("smoke", R.string.glass_style_smoke, R.string.glass_style_smoke_desc),
    /** Apple's Liquid Glass: softly frosted, edges bend/split light, bright rim (Android 13+). */
    Liquid("liquid", R.string.glass_style_liquid, R.string.glass_style_liquid_desc);

    companion object {
        /** Returns the enum value for the stored entryValue, defaulting to Liquid. */
        fun fromEntryValue(value: String?): GlassStyle {
            return entries.firstOrNull { it.entryValue == value } ?: Liquid
        }

        /** All entry values for the preference. */
        val entryValues: Array<String> = entries.map { it.entryValue }.toTypedArray()

        /** All titles for the preference. */
        val entryTitles: Array<Int> = entries.map { it.titleRes }.toTypedArray()
    }
}