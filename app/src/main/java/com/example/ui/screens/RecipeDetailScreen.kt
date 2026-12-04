package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.RecipeEntity
import com.example.model.AppLanguage
import com.example.ui.RasoiStrings
import com.example.ui.components.RecipeCoverImage
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun RecipeDetailScreen(
    recipe: RecipeEntity,
    language: AppLanguage,
    strings: RasoiStrings,
    timerTotalSeconds: Int,
    timerRemainingSeconds: Int,
    timerRunning: Boolean,
    timerLabel: String,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToShopping: () -> Unit,
    onAssignToMealPlan: (Int, String) -> Unit,
    onSubstituteIngredient: (String) -> Unit,
    onStartTimer: (Int, String) -> Unit,
    onToggleTimerPause: () -> Unit,
    onAddMinute: () -> Unit,
    onResetTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ingredients = remember(recipe.ingredientsJson) { recipe.parsedIngredients() }
    val steps = remember(recipe.stepsJson) { recipe.parsedSteps() }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showPlannerDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(bottom = 40.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(290.dp)
                    ) {
                        RecipeCoverImage(
                            imageKey = recipe.imageKey,
                            contentDescription = recipe.localizedTitle(language),
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.45f),
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.72f)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = innerPadding.calculateTopPadding() + 8.dp, start = 12.dp, end = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .testTag("detail_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White
                                )
                            }
                            IconButton(
                                onClick = onToggleFavorite,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .testTag("detail_favorite_button")
                            ) {
                                Icon(
                                    imageVector = if (recipe.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = strings.navFavorites,
                                    tint = if (recipe.isFavorite) Color(0xFFFF6B6B) else Color.White
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = recipe.localizedRegion(language),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondaryContainer
                            )
                            Text(
                                text = recipe.localizedTitle(language),
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = recipe.localizedDescription(language),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Cooking Times & Servings Strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricPill(
                                icon = Icons.Rounded.Schedule,
                                label = strings.prepLabel,
                                value = "${recipe.prepMinutes} ${strings.minsUnit}",
                                modifier = Modifier.weight(1f)
                            )
                            MetricPill(
                                icon = Icons.Rounded.Timer,
                                label = strings.cookLabel,
                                value = "${recipe.cookMinutes} ${strings.minsUnit}",
                                modifier = Modifier.weight(1f)
                            )
                            MetricPill(
                                icon = Icons.Rounded.Restaurant,
                                label = strings.servesLabel,
                                value = "${recipe.servings}",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Action Buttons: Shopping List & Meal Planner
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    onAddToShopping()
                                    scope.launch {
                                        snackbarHostState.showSnackbar("${strings.addToShopping} ✓")
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("detail_add_shopping_button"),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddShoppingCart,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.size(6.dp))
                                Text(strings.addToShopping, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { showPlannerDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("detail_plan_meal_button"),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.size(6.dp))
                                Text(strings.addToPlanner, maxLines = 1)
                            }
                        }

                        // Interactive Cooking Timer Card
                        CookingTimerCard(
                            title = strings.cookingTimerTitle,
                            defaultMinutes = recipe.cookMinutes,
                            recipeTitle = recipe.localizedTitle(language),
                            totalSeconds = timerTotalSeconds,
                            remainingSeconds = timerRemainingSeconds,
                            isRunning = timerRunning,
                            activeLabel = timerLabel,
                            strings = strings,
                            onStart = onStartTimer,
                            onTogglePause = onToggleTimerPause,
                            onAddMinute = onAddMinute,
                            onReset = onResetTimer
                        )

                        Text(
                            text = strings.ingredientsTitle,
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                }

                itemsIndexed(ingredients) { index, ing ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ing.localizedName(language),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                val note = ing.localizedNote(language)
                                val aisleName = strings.aisles[ing.aisleKey].orEmpty()
                                val subLine = listOfNotNull(
                                    "${ing.formattedQuantity()} ${ing.localizedUnit(language)}".trim(),
                                    note.takeIf { it.isNotBlank() },
                                    aisleName.takeIf { it.isNotBlank() }
                                ).joinToString(" • ")
                                Text(
                                    text = subLine,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(
                                onClick = { onSubstituteIngredient(ing.localizedName(language)) },
                                modifier = Modifier.testTag("swap_ingredient_$index")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapHoriz,
                                    contentDescription = strings.swapAction,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.size(4.dp))
                                Text(strings.swapAction)
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = strings.stepsTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }

                itemsIndexed(steps) { index, step ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = CircleShape,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${index + 1}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                                Text(
                                    text = step.localizedText(language),
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (step.timerMinutes > 0) {
                                FilledTonalButton(
                                    onClick = {
                                        onStartTimer(step.timerMinutes, "${recipe.localizedTitle(language)} • Step ${index + 1}")
                                    },
                                    modifier = Modifier.testTag("step_timer_button_$index")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.size(6.dp))
                                    Text("${strings.startTimer} ${step.timerMinutes} ${strings.minsUnit}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPlannerDialog) {
        var selectedDay by remember { mutableIntStateOf(0) }
        var selectedSlot by remember { mutableStateOf("lunch") }
        val slots = listOf(
            "breakfast" to strings.mealBreakfast,
            "lunch" to strings.mealLunch,
            "dinner" to strings.mealDinner,
            "snack" to strings.mealSnack
        )
        AlertDialog(
            onDismissRequest = { showPlannerDialog = false },
            title = { Text(strings.addToPlanner) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        strings.weekdays.forEachIndexed { idx, day ->
                            Surface(
                                onClick = { selectedDay = idx },
                                color = if (selectedDay == idx) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant,
                                shape = CircleShape,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = day,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selectedDay == idx) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider()
                    slots.forEach { (slotKey, slotLabel) ->
                        Surface(
                            onClick = { selectedSlot = slotKey },
                            color = if (selectedSlot == slotKey) MaterialTheme.colorScheme.primaryContainer
                            else Color.Transparent,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = slotLabel,
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAssignToMealPlan(selectedDay, selectedSlot)
                        showPlannerDialog = false
                        scope.launch {
                            snackbarHostState.showSnackbar("${strings.addToPlanner} ✓")
                        }
                    }
                ) {
                    Text(strings.saveRecipeButton)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPlannerDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun MetricPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CookingTimerCard(
    title: String,
    defaultMinutes: Int,
    recipeTitle: String,
    totalSeconds: Int,
    remainingSeconds: Int,
    isRunning: Boolean,
    activeLabel: String,
    strings: RasoiStrings,
    onStart: (Int, String) -> Unit,
    onTogglePause: () -> Unit,
    onAddMinute: () -> Unit,
    onReset: () -> Unit
) {
    val displaySeconds = if (totalSeconds > 0) remainingSeconds else defaultMinutes * 60
    val mins = displaySeconds / 60
    val secs = displaySeconds % 60
    val formatted = String.format(Locale.US, "%02d:%02d", mins, secs)
    val progress = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds.toFloat() else 1f

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    if (activeLabel.isNotBlank()) {
                        Text(
                            text = activeLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
                Text(
                    text = formatted,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            if (totalSeconds > 0) {
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (totalSeconds == 0) onStart(defaultMinutes, recipeTitle)
                        else onTogglePause()
                    },
                    modifier = Modifier.testTag("timer_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(4.dp))
                    Text(if (isRunning) strings.pauseTimer else strings.startTimer)
                }
                OutlinedButton(
                    onClick = onAddMinute,
                    modifier = Modifier.testTag("timer_add_min_button")
                ) {
                    Text("+1 ${strings.minsUnit}")
                }
                if (totalSeconds > 0) {
                    IconButton(
                        onClick = onReset,
                        modifier = Modifier.testTag("timer_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = strings.resetTimer
                        )
                    }
                }
            }
        }
    }
}
