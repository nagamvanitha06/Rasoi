package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.RasoiRepository
import com.example.data.local.MealPlanEntity
import com.example.data.local.RecipeEntity
import com.example.data.local.ShoppingItemEntity
import com.example.data.local.serializeIngredients
import com.example.data.local.serializeSteps
import com.example.data.prefs.UserSessionState
import com.example.model.AppLanguage
import com.example.model.RecipeIngredient
import com.example.model.RecipeStep
import com.example.model.SubstitutionResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SubstitutionUiState {
    data object Idle : SubstitutionUiState
    data object Loading : SubstitutionUiState
    data class Success(val result: SubstitutionResult) : SubstitutionUiState
    data class Error(val message: String) : SubstitutionUiState
}

enum class MainTab {
    HOME, FAVORITES, PLANNER, SHOPPING
}

data class VoiceActionFeedback(
    val transcript: String,
    val targetTab: MainTab? = null,
    val openAddRecipe: Boolean = false,
    val openSubstitutionFor: String? = null
)

class RasoiViewModel(
    private val repository: RasoiRepository
) : ViewModel() {

    val sessionState: StateFlow<UserSessionState> = repository.sessionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UserSessionState())

    val allRecipes: StateFlow<List<RecipeEntity>> = repository.recipes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val mealPlans: StateFlow<List<MealPlanEntity>> = repository.mealPlans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val shoppingItems: StateFlow<List<ShoppingItemEntity>> = repository.shoppingItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("all")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val filteredRecipes: StateFlow<List<RecipeEntity>> = combine(
        allRecipes,
        _searchQuery,
        _selectedCategory
    ) { recipes, query, category ->
        val trimmed = query.trim().lowercase()
        recipes.filter { recipe ->
            val categoryMatch = when (category) {
                "all" -> true
                "custom" -> recipe.isUserCreated
                else -> recipe.categoryKey == category
            }
            if (!categoryMatch) return@filter false
            if (trimmed.isEmpty()) return@filter true
            recipe.titleEn.lowercase().contains(trimmed) ||
                recipe.titleHi.lowercase().contains(trimmed) ||
                recipe.titleTe.lowercase().contains(trimmed) ||
                recipe.regionEn.lowercase().contains(trimmed) ||
                recipe.regionHi.lowercase().contains(trimmed) ||
                recipe.regionTe.lowercase().contains(trimmed) ||
                recipe.ingredientsJson.lowercase().contains(trimmed)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _substitutionState = MutableStateFlow<SubstitutionUiState>(SubstitutionUiState.Idle)
    val substitutionState: StateFlow<SubstitutionUiState> = _substitutionState.asStateFlow()

    private val _timerTotalSeconds = MutableStateFlow(0)
    val timerTotalSeconds: StateFlow<Int> = _timerTotalSeconds.asStateFlow()

    private val _timerRemainingSeconds = MutableStateFlow(0)
    val timerRemainingSeconds: StateFlow<Int> = _timerRemainingSeconds.asStateFlow()

    private val _timerRunning = MutableStateFlow(false)
    val timerRunning: StateFlow<Boolean> = _timerRunning.asStateFlow()

    private val _timerLabel = MutableStateFlow("")
    val timerLabel: StateFlow<String> = _timerLabel.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun observeRecipe(recipeId: Long) = repository.observeRecipe(recipeId)

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.setLanguage(language)
        }
    }

    fun signIn(name: String, email: String) {
        viewModelScope.launch {
            val resolvedName = name.trim().ifBlank { "Home Chef" }
            val resolvedEmail = email.trim().ifBlank { "chef@rasoi.local" }
            repository.signIn(resolvedName, resolvedEmail)
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(categoryKey: String) {
        _selectedCategory.value = categoryKey
    }

    fun toggleFavorite(recipe: RecipeEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(recipe.id, recipe.isFavorite)
        }
    }

    fun addCustomRecipe(
        title: String,
        region: String,
        description: String,
        categoryKey: String,
        prepMinutes: Int,
        cookMinutes: Int,
        servings: Int,
        imageKey: String,
        ingredients: List<RecipeIngredient>,
        steps: List<RecipeStep>,
        onSaved: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val entity = RecipeEntity(
                titleEn = title,
                titleHi = title,
                titleTe = title,
                regionEn = region.ifBlank { "Home Kitchen" },
                regionHi = region.ifBlank { "घर का स्वाद" },
                regionTe = region.ifBlank { "ఇంటి వంటకం" },
                categoryKey = categoryKey,
                descriptionEn = description.ifBlank { "Family traditional recipe saved in Rasoi." },
                descriptionHi = description.ifBlank { "रसोई में सहेजा गया पारंपरिक पारिवारिक व्यंजन।" },
                descriptionTe = description.ifBlank { "రసోయిలో సేవ్ చేసిన సంప్రదాయ ఇంటి వంటకం." },
                prepMinutes = prepMinutes.coerceAtLeast(1),
                cookMinutes = cookMinutes.coerceAtLeast(1),
                servings = servings.coerceAtLeast(1),
                difficultyKey = "medium",
                imageKey = imageKey,
                ingredientsJson = serializeIngredients(ingredients),
                stepsJson = serializeSteps(steps),
                isFavorite = false,
                isUserCreated = true
            )
            val newId = repository.addRecipe(entity)
            onSaved(newId)
        }
    }

    fun addMealPlan(dayIndex: Int, mealSlot: String, recipe: RecipeEntity) {
        viewModelScope.launch {
            repository.addMealPlan(dayIndex, mealSlot, recipe)
        }
    }

    fun removeMealPlan(planId: Long) {
        viewModelScope.launch {
            repository.removeMealPlan(planId)
        }
    }

    fun addRecipeToShoppingList(recipe: RecipeEntity) {
        viewModelScope.launch {
            repository.addRecipeIngredientsToShoppingList(recipe, sessionState.value.language)
        }
    }

    fun generateShoppingListFromPlanner(onComplete: (Int) -> Unit) {
        viewModelScope.launch {
            val count = repository.generateShoppingListFromMealPlan(sessionState.value.language)
            onComplete(count)
        }
    }

    fun addCustomShoppingItem(name: String, quantity: String, aisleKey: String) {
        viewModelScope.launch {
            repository.addCustomShoppingItem(name, quantity, aisleKey)
        }
    }

    fun toggleShoppingItem(item: ShoppingItemEntity) {
        viewModelScope.launch {
            repository.toggleShoppingItem(item.id, item.isChecked)
        }
    }

    fun clearCheckedShoppingItems() {
        viewModelScope.launch {
            repository.clearCheckedShoppingItems()
        }
    }

    fun lookupSubstitution(ingredientName: String, recipeTitle: String = "") {
        if (ingredientName.isBlank()) return
        viewModelScope.launch {
            _substitutionState.value = SubstitutionUiState.Loading
            try {
                val result = repository.suggestSubstitutions(
                    ingredientName = ingredientName.trim(),
                    recipeTitle = recipeTitle,
                    language = sessionState.value.language
                )
                _substitutionState.value = SubstitutionUiState.Success(result)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _substitutionState.value = SubstitutionUiState.Error(
                    e.localizedMessage ?: "Unable to fetch substitution suggestions."
                )
            }
        }
    }

    fun resetSubstitutionState() {
        _substitutionState.value = SubstitutionUiState.Idle
    }

    fun startTimer(minutes: Int, label: String) {
        val total = (minutes.coerceAtLeast(1)) * 60
        timerJob?.cancel()
        _timerLabel.value = label
        _timerTotalSeconds.value = total
        _timerRemainingSeconds.value = total
        _timerRunning.value = true
        launchTicker()
    }

    fun toggleTimerPauseResume() {
        if (_timerRemainingSeconds.value <= 0) return
        if (_timerRunning.value) {
            timerJob?.cancel()
            _timerRunning.value = false
        } else {
            _timerRunning.value = true
            launchTicker()
        }
    }

    fun addOneMinuteToTimer() {
        _timerTotalSeconds.value += 60
        _timerRemainingSeconds.value += 60
    }

    fun stopAndResetTimer() {
        timerJob?.cancel()
        _timerRunning.value = false
        _timerRemainingSeconds.value = 0
        _timerTotalSeconds.value = 0
        _timerLabel.value = ""
    }

    private fun launchTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_timerRemainingSeconds.value > 0 && _timerRunning.value) {
                delay(1000L)
                if (_timerRemainingSeconds.value > 0) {
                    _timerRemainingSeconds.value -= 1
                }
            }
            if (_timerRemainingSeconds.value == 0) {
                _timerRunning.value = false
            }
        }
    }

    fun processVoiceCommand(rawTranscript: String): VoiceActionFeedback {
        val cleaned = rawTranscript.trim()
        val lower = cleaned.lowercase()
        return when {
            lower.contains("hindi") || lower.contains("हिन्दी") || lower.contains("हिंदी") -> {
                setLanguage(AppLanguage.HINDI)
                VoiceActionFeedback(cleaned)
            }
            lower.contains("telugu") || lower.contains("తెలుగు") -> {
                setLanguage(AppLanguage.TELUGU)
                VoiceActionFeedback(cleaned)
            }
            lower.contains("english") || lower.contains("ఇంగ్లీష్") -> {
                setLanguage(AppLanguage.ENGLISH)
                VoiceActionFeedback(cleaned)
            }
            lower.contains("planner") || lower.contains("plan") || lower.contains("प्लानर") || lower.contains("ప్లానర్") -> {
                VoiceActionFeedback(cleaned, targetTab = MainTab.PLANNER)
            }
            lower.contains("shopping") || lower.contains("shop") || lower.contains("grocery") || lower.contains("शॉपिंग") || lower.contains("షాపింగ్") -> {
                VoiceActionFeedback(cleaned, targetTab = MainTab.SHOPPING)
            }
            lower.contains("favorite") || lower.contains("पसंदीदा") || lower.contains("ఇష్టమైన") -> {
                VoiceActionFeedback(cleaned, targetTab = MainTab.FAVORITES)
            }
            lower.contains("add recipe") || lower.contains("new recipe") || lower.contains("नया व्यंजन") || lower.contains("కొత్త వంటకం") -> {
                VoiceActionFeedback(cleaned, openAddRecipe = true)
            }
            lower.contains("substitute") || lower.contains("swap") || lower.contains("विकल्प") || lower.contains("ప్రత్యామ్నాయం") -> {
                val queryTerm = lower
                    .replace("substitute", "")
                    .replace("swap", "")
                    .replace("for", "")
                    .replace("विकल्प", "")
                    .replace("ప్రత్యామ్నాయం", "")
                    .trim()
                    .ifBlank { "Ghee" }
                VoiceActionFeedback(cleaned, openSubstitutionFor = queryTerm)
            }
            else -> {
                val query = cleaned
                    .replace(Regex("^(search|find|show|open|recipe for)\\s+", RegexOption.IGNORE_CASE), "")
                    .replace("खोजें", "")
                    .replace("వెతుకు", "")
                    .trim()
                _selectedCategory.value = "all"
                _searchQuery.value = query
                VoiceActionFeedback(cleaned, targetTab = MainTab.HOME)
            }
        }
    }

    class Factory(private val repository: RasoiRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RasoiViewModel(repository) as T
        }
    }
}
