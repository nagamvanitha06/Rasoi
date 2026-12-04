package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.RecipeIngredient
import com.example.model.RecipeStep
import com.example.ui.RasoiStrings
import com.example.ui.components.RecipeCoverImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRecipeScreen(
    strings: RasoiStrings,
    onBack: () -> Unit,
    onSaveRecipe: (
        title: String,
        region: String,
        description: String,
        categoryKey: String,
        prepMinutes: Int,
        cookMinutes: Int,
        servings: Int,
        imageKey: String,
        ingredients: List<RecipeIngredient>,
        steps: List<RecipeStep>
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var prepMinutes by remember { mutableStateOf("15") }
    var cookMinutes by remember { mutableStateOf("25") }
    var servings by remember { mutableStateOf("4") }
    var categoryKey by remember { mutableStateOf("south") }
    var imageKey by remember { mutableStateOf("thali") }

    var ingName by remember { mutableStateOf("") }
    var ingQty by remember { mutableStateOf("1") }
    var ingUnit by remember { mutableStateOf("cup") }
    val ingredients = remember { mutableStateListOf<RecipeIngredient>() }

    var stepText by remember { mutableStateOf("") }
    var stepTimer by remember { mutableStateOf("5") }
    val steps = remember { mutableStateListOf<RecipeStep>() }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            imageKey = "uri:$uri"
        }
    }

    val categories = listOf(
        "south" to strings.catSouth,
        "north" to strings.catNorth,
        "rice_dal" to strings.catRiceDal,
        "sweets" to strings.catSweets
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.addRecipeTitle) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Cover Photo Preview + Zero-Permission Android Photo Picker
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(MaterialTheme.shapes.large)
                ) {
                    RecipeCoverImage(
                        imageKey = imageKey,
                        contentDescription = strings.pickPhotoLabel,
                        modifier = Modifier.fillMaxSize()
                    )
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .testTag("add_recipe_pick_photo")
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(strings.pickPhotoLabel)
                    }
                }

                // Preset traditional art selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("thali", "biryani", "dosa", "kheer").forEach { key ->
                        val selected = imageKey == key
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(MaterialTheme.shapes.small)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant,
                                    shape = MaterialTheme.shapes.small
                                )
                                .clickable { imageKey = key }
                        ) {
                            RecipeCoverImage(
                                imageKey = key,
                                contentDescription = key,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.recipeNameLabel) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_recipe_title_input")
                )

                OutlinedTextField(
                    value = region,
                    onValueChange = { region = it },
                    label = { Text(strings.regionLabel) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(strings.descriptionLabel) },
                    minLines = 2,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(text = strings.categoryLabel, style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { (key, label) ->
                        FilterChip(
                            selected = categoryKey == key,
                            onClick = { categoryKey = key },
                            label = { Text(label) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = prepMinutes,
                        onValueChange = { prepMinutes = it.filter(Char::isDigit) },
                        label = { Text(strings.prepMinsLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = cookMinutes,
                        onValueChange = { cookMinutes = it.filter(Char::isDigit) },
                        label = { Text(strings.cookMinsLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = servings,
                        onValueChange = { servings = it.filter(Char::isDigit) },
                        label = { Text(strings.servingsLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Ingredients Builder
                Text(text = strings.ingredientsTitle, style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = ingName,
                        onValueChange = { ingName = it },
                        label = { Text(strings.addIngredientLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1.6f)
                    )
                    OutlinedTextField(
                        value = ingQty,
                        onValueChange = { ingQty = it },
                        label = { Text(strings.qtyLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(0.7f)
                    )
                    OutlinedTextField(
                        value = ingUnit,
                        onValueChange = { ingUnit = it },
                        label = { Text(strings.unitLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                    IconButton(
                        onClick = {
                            if (ingName.isNotBlank()) {
                                ingredients.add(
                                    RecipeIngredient(
                                        nameEn = ingName.trim(),
                                        nameHi = ingName.trim(),
                                        nameTe = ingName.trim(),
                                        quantity = ingQty.toDoubleOrNull() ?: 1.0,
                                        unitEn = ingUnit.trim(),
                                        unitHi = ingUnit.trim(),
                                        unitTe = ingUnit.trim(),
                                        aisleKey = "spices"
                                    )
                                )
                                ingName = ""
                            }
                        },
                        modifier = Modifier.testTag("add_recipe_ing_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add ingredient")
                    }
                }

                ingredients.forEachIndexed { idx, ing ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${ing.nameEn} • ${ing.formattedQuantity()} ${ing.unitEn}")
                            IconButton(onClick = { ingredients.removeAt(idx) }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Remove")
                            }
                        }
                    }
                }

                // Steps Builder
                Text(text = strings.stepsTitle, style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = stepText,
                        onValueChange = { stepText = it },
                        label = { Text(strings.addStepLabel) },
                        modifier = Modifier.weight(2f)
                    )
                    OutlinedTextField(
                        value = stepTimer,
                        onValueChange = { stepTimer = it.filter(Char::isDigit) },
                        label = { Text(strings.minsUnit) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.7f)
                    )
                    IconButton(
                        onClick = {
                            if (stepText.isNotBlank()) {
                                steps.add(
                                    RecipeStep(
                                        textEn = stepText.trim(),
                                        textHi = stepText.trim(),
                                        textTe = stepText.trim(),
                                        timerMinutes = stepTimer.toIntOrNull() ?: 0
                                    )
                                )
                                stepText = ""
                            }
                        },
                        modifier = Modifier.testTag("add_recipe_step_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add step")
                    }
                }

                steps.forEachIndexed { idx, step ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${idx + 1}. ${step.textEn} (${step.timerMinutes}m)", modifier = Modifier.weight(1f))
                            IconButton(onClick = { steps.removeAt(idx) }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Remove")
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        val finalIngredients = if (ingredients.isNotEmpty()) ingredients.toList()
                        else listOf(
                            RecipeIngredient("Traditional Spice Mix", "गरम मसाला", "మసాలా పొడి", 1.0, "tbsp", "बड़ा चम्मच", "టేబుల్ స్పూన్", "spices")
                        )
                        val finalSteps = if (steps.isNotEmpty()) steps.toList()
                        else listOf(
                            RecipeStep("Slow-cook with aromatic spices until tender and fragrant.", "मसालों के साथ धीमी आंच पर पकाएं।", "సుగంధ మసాలాలతో తక్కువ మంటపై ఉడికించండి.", cookMinutes.toIntOrNull() ?: 15)
                        )
                        onSaveRecipe(
                            title.trim(),
                            region.trim(),
                            description.trim(),
                            categoryKey,
                            prepMinutes.toIntOrNull() ?: 15,
                            cookMinutes.toIntOrNull() ?: 25,
                            servings.toIntOrNull() ?: 4,
                            imageKey,
                            finalIngredients,
                            finalSteps
                        )
                    },
                    enabled = title.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_recipe_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(strings.saveRecipeButton, style = MaterialTheme.typography.titleMedium)
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
