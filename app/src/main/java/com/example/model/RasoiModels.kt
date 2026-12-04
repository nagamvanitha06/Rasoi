package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val shortBadge: String,
    val speechLocaleTag: String
) {
    ENGLISH("en", "English", "EN", "en-IN"),
    HINDI("hi", "हिन्दी", "हिं", "hi-IN"),
    TELUGU("te", "తెలుగు", "తె", "te-IN");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

data class RecipeIngredient(
    val nameEn: String,
    val nameHi: String,
    val nameTe: String,
    val quantity: Double,
    val unitEn: String,
    val unitHi: String,
    val unitTe: String,
    val aisleKey: String,
    val noteEn: String = "",
    val noteHi: String = "",
    val noteTe: String = ""
) {
    fun localizedName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.HINDI -> nameHi
        AppLanguage.TELUGU -> nameTe
    }

    fun localizedUnit(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> unitEn
        AppLanguage.HINDI -> unitHi
        AppLanguage.TELUGU -> unitTe
    }

    fun localizedNote(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> noteEn
        AppLanguage.HINDI -> noteHi
        AppLanguage.TELUGU -> noteTe
    }

    fun formattedQuantity(): String {
        return if (quantity % 1.0 == 0.0) quantity.toInt().toString()
        else String.format(java.util.Locale.US, "%.1f", quantity)
    }
}

data class RecipeStep(
    val textEn: String,
    val textHi: String,
    val textTe: String,
    val timerMinutes: Int = 0
) {
    fun localizedText(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> textEn
        AppLanguage.HINDI -> textHi
        AppLanguage.TELUGU -> textTe
    }
}

data class SubstitutionOption(
    val substituteName: String,
    val ratio: String,
    val flavorNote: String
)

data class SubstitutionResult(
    val ingredient: String,
    val options: List<SubstitutionOption>,
    val chefTip: String,
    val isSamplePlaceholder: Boolean = true
)

@DrawableRes
fun drawableForImageKey(imageKey: String): Int = when (imageKey) {
    "biryani" -> R.drawable.img_biryani_1796370427958
    "dosa" -> R.drawable.img_dosa_sambar_1796370429309
    "kheer" -> R.drawable.img_dessert_kheer_1796370429631
    else -> R.drawable.img_hero_thali_1796370429162
}
