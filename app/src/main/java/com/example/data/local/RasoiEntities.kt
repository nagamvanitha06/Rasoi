package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.AppLanguage
import com.example.model.RecipeIngredient
import com.example.model.RecipeStep
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val titleEn: String,
    val titleHi: String,
    val titleTe: String,
    val regionEn: String,
    val regionHi: String,
    val regionTe: String,
    val categoryKey: String,
    val descriptionEn: String,
    val descriptionHi: String,
    val descriptionTe: String,
    val prepMinutes: Int,
    val cookMinutes: Int,
    val servings: Int,
    val difficultyKey: String,
    val imageKey: String,
    val ingredientsJson: String,
    val stepsJson: String,
    val isFavorite: Boolean = false,
    val isUserCreated: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun localizedTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> titleEn.ifBlank { titleHi.ifBlank { titleTe } }
        AppLanguage.HINDI -> titleHi.ifBlank { titleEn }
        AppLanguage.TELUGU -> titleTe.ifBlank { titleEn }
    }

    fun localizedRegion(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> regionEn
        AppLanguage.HINDI -> regionHi.ifBlank { regionEn }
        AppLanguage.TELUGU -> regionTe.ifBlank { regionEn }
    }

    fun localizedDescription(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> descriptionEn
        AppLanguage.HINDI -> descriptionHi.ifBlank { descriptionEn }
        AppLanguage.TELUGU -> descriptionTe.ifBlank { descriptionEn }
    }

    fun totalMinutes(): Int = prepMinutes + cookMinutes

    fun parsedIngredients(): List<RecipeIngredient> = parseIngredientsJson(ingredientsJson)

    fun parsedSteps(): List<RecipeStep> = parseStepsJson(stepsJson)
}

@Entity(tableName = "meal_plans")
data class MealPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dayIndex: Int,
    val mealSlot: String,
    val recipeId: Long,
    val recipeTitleEn: String,
    val recipeTitleHi: String,
    val recipeTitleTe: String,
    val imageKey: String
) {
    fun localizedRecipeTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> recipeTitleEn
        AppLanguage.HINDI -> recipeTitleHi.ifBlank { recipeTitleEn }
        AppLanguage.TELUGU -> recipeTitleTe.ifBlank { recipeTitleEn }
    }
}

@Entity(tableName = "shopping_items")
data class ShoppingItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val nameEn: String,
    val nameHi: String,
    val nameTe: String,
    val quantityText: String,
    val aisleKey: String,
    val sourceRecipeTitle: String,
    val isChecked: Boolean = false
) {
    fun localizedName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.HINDI -> nameHi.ifBlank { nameEn }
        AppLanguage.TELUGU -> nameTe.ifBlank { nameEn }
    }
}

fun serializeIngredients(items: List<RecipeIngredient>): String {
    val array = JSONArray()
    items.forEach { item ->
        array.put(JSONObject().apply {
            put("nameEn", item.nameEn)
            put("nameHi", item.nameHi)
            put("nameTe", item.nameTe)
            put("quantity", item.quantity)
            put("unitEn", item.unitEn)
            put("unitHi", item.unitHi)
            put("unitTe", item.unitTe)
            put("aisleKey", item.aisleKey)
            put("noteEn", item.noteEn)
            put("noteHi", item.noteHi)
            put("noteTe", item.noteTe)
        })
    }
    return array.toString()
}

fun parseIngredientsJson(json: String): List<RecipeIngredient> = try {
    val array = JSONArray(json)
    List(array.length()) { index ->
        val obj = array.getJSONObject(index)
        RecipeIngredient(
            nameEn = obj.optString("nameEn"),
            nameHi = obj.optString("nameHi"),
            nameTe = obj.optString("nameTe"),
            quantity = obj.optDouble("quantity", 1.0),
            unitEn = obj.optString("unitEn"),
            unitHi = obj.optString("unitHi"),
            unitTe = obj.optString("unitTe"),
            aisleKey = obj.optString("aisleKey", "other"),
            noteEn = obj.optString("noteEn"),
            noteHi = obj.optString("noteHi"),
            noteTe = obj.optString("noteTe")
        )
    }
} catch (_: Exception) {
    emptyList()
}

fun serializeSteps(steps: List<RecipeStep>): String {
    val array = JSONArray()
    steps.forEach { step ->
        array.put(JSONObject().apply {
            put("en", step.textEn)
            put("hi", step.textHi)
            put("te", step.textTe)
            put("timerMinutes", step.timerMinutes)
        })
    }
    return array.toString()
}

fun parseStepsJson(json: String): List<RecipeStep> = try {
    val array = JSONArray(json)
    List(array.length()) { index ->
        val obj = array.getJSONObject(index)
        RecipeStep(
            textEn = obj.optString("en"),
            textHi = obj.optString("hi"),
            textTe = obj.optString("te"),
            timerMinutes = obj.optInt("timerMinutes", 0)
        )
    }
} catch (_: Exception) {
    emptyList()
}
