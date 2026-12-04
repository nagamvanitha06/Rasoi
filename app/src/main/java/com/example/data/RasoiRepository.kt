package com.example.data

import com.example.data.ai.AiSubstitutionRepository
import com.example.data.local.MealPlanEntity
import com.example.data.local.RasoiDao
import com.example.data.local.RecipeEntity
import com.example.data.local.ShoppingItemEntity
import com.example.data.prefs.SessionPreferences
import com.example.data.prefs.UserSessionState
import com.example.model.AppLanguage
import com.example.model.SubstitutionResult
import kotlinx.coroutines.flow.Flow
import java.util.Locale

class RasoiRepository(
    private val dao: RasoiDao,
    private val sessionPreferences: SessionPreferences,
    private val aiSubstitutionRepository: AiSubstitutionRepository
) {
    val recipes: Flow<List<RecipeEntity>> = dao.observeAllRecipes()
    val mealPlans: Flow<List<MealPlanEntity>> = dao.observeMealPlans()
    val shoppingItems: Flow<List<ShoppingItemEntity>> = dao.observeShoppingItems()
    val sessionFlow: Flow<UserSessionState> = sessionPreferences.sessionFlow

    fun observeRecipe(id: Long): Flow<RecipeEntity?> = dao.observeRecipeById(id)

    suspend fun ensureSeeded() {
        if (dao.getRecipeCount() == 0) {
            dao.insertRecipes(SeedRecipes.initialRecipes())
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        sessionPreferences.setLanguage(language)
    }

    suspend fun signIn(name: String, email: String) {
        sessionPreferences.signIn(name, email)
    }

    suspend fun signOut() {
        sessionPreferences.signOut()
    }

    suspend fun toggleFavorite(recipeId: Long, currentFavorite: Boolean) {
        dao.updateFavorite(recipeId, !currentFavorite)
    }

    suspend fun addRecipe(recipe: RecipeEntity): Long {
        return dao.insertRecipe(recipe)
    }

    suspend fun deleteRecipe(recipeId: Long) {
        dao.deleteRecipe(recipeId)
    }

    suspend fun addMealPlan(dayIndex: Int, mealSlot: String, recipe: RecipeEntity) {
        dao.insertMealPlan(
            MealPlanEntity(
                dayIndex = dayIndex,
                mealSlot = mealSlot,
                recipeId = recipe.id,
                recipeTitleEn = recipe.titleEn,
                recipeTitleHi = recipe.titleHi,
                recipeTitleTe = recipe.titleTe,
                imageKey = recipe.imageKey
            )
        )
    }

    suspend fun removeMealPlan(planId: Long) {
        dao.deleteMealPlanById(planId)
    }

    suspend fun clearMealPlan() {
        dao.clearMealPlans()
    }

    suspend fun addRecipeIngredientsToShoppingList(recipe: RecipeEntity, language: AppLanguage) {
        val items = recipe.parsedIngredients().map { ing ->
            ShoppingItemEntity(
                nameEn = ing.nameEn,
                nameHi = ing.nameHi,
                nameTe = ing.nameTe,
                quantityText = "${ing.formattedQuantity()} ${ing.localizedUnit(language)}".trim(),
                aisleKey = ing.aisleKey,
                sourceRecipeTitle = recipe.localizedTitle(language),
                isChecked = false
            )
        }
        if (items.isNotEmpty()) {
            dao.insertShoppingItems(items)
        }
    }

    /**
     * Aggregates all ingredients across the weekly Meal Planner, merging matching ingredients
     * and summing quantities where units match.
     */
    suspend fun generateShoppingListFromMealPlan(language: AppLanguage): Int {
        val plans = dao.getMealPlansOnce()
        if (plans.isEmpty()) return 0

        val recipeCounts = plans.groupingBy { it.recipeId }.eachCount()
        data class AggKey(val nameKey: String, val unitEn: String)
        data class AggBucket(
            val nameEn: String,
            val nameHi: String,
            val nameTe: String,
            var totalQty: Double,
            val unitEn: String,
            val unitHi: String,
            val unitTe: String,
            val aisleKey: String,
            val sources: MutableSet<String>
        )

        val buckets = linkedMapOf<AggKey, AggBucket>()

        for ((recipeId, count) in recipeCounts) {
            val recipe = dao.getRecipeByIdOnce(recipeId) ?: continue
            val recipeLabel = recipe.localizedTitle(language)
            for (ing in recipe.parsedIngredients()) {
                val key = AggKey(ing.nameEn.trim().lowercase(Locale.US), ing.unitEn.trim().lowercase(Locale.US))
                val existing = buckets[key]
                if (existing == null) {
                    buckets[key] = AggBucket(
                        nameEn = ing.nameEn,
                        nameHi = ing.nameHi,
                        nameTe = ing.nameTe,
                        totalQty = ing.quantity * count,
                        unitEn = ing.unitEn,
                        unitHi = ing.unitHi,
                        unitTe = ing.unitTe,
                        aisleKey = ing.aisleKey,
                        sources = mutableSetOf(recipeLabel)
                    )
                } else {
                    existing.totalQty += ing.quantity * count
                    existing.sources.add(recipeLabel)
                }
            }
        }

        val entities = buckets.values.map { b ->
            val qtyFormatted = if (b.totalQty % 1.0 == 0.0) b.totalQty.toInt().toString()
            else String.format(Locale.US, "%.1f", b.totalQty)
            val unit = when (language) {
                AppLanguage.ENGLISH -> b.unitEn
                AppLanguage.HINDI -> b.unitHi.ifBlank { b.unitEn }
                AppLanguage.TELUGU -> b.unitTe.ifBlank { b.unitEn }
            }
            ShoppingItemEntity(
                nameEn = b.nameEn,
                nameHi = b.nameHi,
                nameTe = b.nameTe,
                quantityText = "$qtyFormatted $unit".trim(),
                aisleKey = b.aisleKey,
                sourceRecipeTitle = b.sources.joinToString(", "),
                isChecked = false
            )
        }

        dao.clearShoppingItems()
        dao.insertShoppingItems(entities)
        return entities.size
    }

    suspend fun addCustomShoppingItem(name: String, quantity: String, aisleKey: String) {
        if (name.isBlank()) return
        dao.insertShoppingItem(
            ShoppingItemEntity(
                nameEn = name.trim(),
                nameHi = name.trim(),
                nameTe = name.trim(),
                quantityText = quantity.trim().ifBlank { "1" },
                aisleKey = aisleKey,
                sourceRecipeTitle = "Pantry",
                isChecked = false
            )
        )
    }

    suspend fun toggleShoppingItem(id: Long, currentChecked: Boolean) {
        dao.updateShoppingChecked(id, !currentChecked)
    }

    suspend fun clearCheckedShoppingItems() {
        dao.deleteCheckedShoppingItems()
    }

    suspend fun clearAllShoppingItems() {
        dao.clearShoppingItems()
    }

    suspend fun suggestSubstitutions(
        ingredientName: String,
        recipeTitle: String,
        language: AppLanguage
    ): SubstitutionResult {
        return aiSubstitutionRepository.suggestSubstitutions(ingredientName, recipeTitle, language)
    }
}
