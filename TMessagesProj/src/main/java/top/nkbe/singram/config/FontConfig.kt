package top.nkbe.singram.config

/**
 * Domain-specific configuration for fonts and typography in Singram.
 * Consolidates typeface toggles, font weight fallback, and custom font paths.
 */
object FontConfig {
    val typeface: ConfigItem
        get() = SinConfig.typeface

    val disableBoldFont: ConfigItem
        get() = SinConfig.disableBoldFont

    val forceFontWeightFallback: ConfigItem
        get() = SinConfig.forceFontWeightFallback

    val customFontRegular: ConfigItem
        get() = SinConfig.customFontRegular

    val customFontBold: ConfigItem
        get() = SinConfig.customFontBold

    val customFontItalic: ConfigItem
        get() = SinConfig.customFontItalic

    val customFontMono: ConfigItem
        get() = SinConfig.customFontMono

    val inputFieldTextSize: ConfigItem
        get() = SinConfig.inputFieldTextSize
}
