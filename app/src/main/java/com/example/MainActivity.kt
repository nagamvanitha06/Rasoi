package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.RasoiRepository
import com.example.data.ai.PlaceholderAiSubstitutionRepository
import com.example.data.local.RasoiDatabase
import com.example.data.prefs.SessionPreferences
import com.example.ui.MainTab
import com.example.ui.RasoiViewModel
import com.example.ui.screens.AddRecipeScreen
import com.example.ui.screens.AuthPortalScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MealPlannerScreen
import com.example.ui.screens.RecipeDetailScreen
import com.example.ui.screens.ShoppingListScreen
import com.example.ui.screens.SubstitutionBottomSheet
import com.example.ui.screens.VoiceCommandSheet
import com.example.ui.stringsFor
import com.example.ui.theme.RasoiTheme
import kotlinx.coroutines.launch

private const val ROUTE_HOME = "home"
private const val ROUTE_FAVORITES = "favorites"
private const val ROUTE_PLANNER = "planner"
private const val ROUTE_SHOPPING = "shopping"
private const val ROUTE_ADD_RECIPE = "add_recipe"
private const val ROUTE_DETAIL = "detail"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RasoiTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RasoiRoot()
                }
            }
        }
    }
}

private data class NavDestinationItem(
    val route: String,
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun RasoiRoot() {
    val context = LocalContext.current
    val repository = remember(context.applicationContext) {
        val db = RasoiDatabase.getInstance(context.applicationContext)
        RasoiRepository(
            dao = db.rasoiDao(),
            sessionPreferences = SessionPreferences(context.applicationContext),
            aiSubstitutionRepository = PlaceholderAiSubstitutionRepository()
        )
    }
    val viewModel: RasoiViewModel = viewModel(
        factory = RasoiViewModel.Factory(repository)
    )

    val session by viewModel.sessionState.collectAsStateWithLifecycle()
    val strings = remember(session.language) { stringsFor(session.language) }

    if (!session.isLoggedIn) {
        AuthPortalScreen(
            language = session.language,
            strings = strings,
            onLanguageSelected = viewModel::setLanguage,
            onSignIn = viewModel::signIn
        )
    } else {
        RasoiMainShell(
            viewModel = viewModel,
            chefName = session.chefName,
            language = session.language,
            strings = strings
        )
    }
}

@Composable
private fun RasoiMainShell(
    viewModel: RasoiViewModel,
    chefName: String,
    language: com.example.model.AppLanguage,
    strings: com.example.ui.RasoiStrings
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME

    val allRecipes by viewModel.allRecipes.collectAsStateWithLifecycle()
    val filteredRecipes by viewModel.filteredRecipes.collectAsStateWithLifecycle()
    val mealPlans by viewModel.mealPlans.collectAsStateWithLifecycle()
    val shoppingItems by viewModel.shoppingItems.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val substitutionState by viewModel.substitutionState.collectAsStateWithLifecycle()

    val timerTotalSeconds by viewModel.timerTotalSeconds.collectAsStateWithLifecycle()
    val timerRemainingSeconds by viewModel.timerRemainingSeconds.collectAsStateWithLifecycle()
    val timerRunning by viewModel.timerRunning.collectAsStateWithLifecycle()
    val timerLabel by viewModel.timerLabel.collectAsStateWithLifecycle()

    var showVoiceSheet by remember { mutableStateOf(false) }
    var substitutionSeedIngredient by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val navItems = remember(strings) {
        listOf(
            NavDestinationItem(ROUTE_HOME, MainTab.HOME, strings.navHome, Icons.Rounded.Home, Icons.Outlined.Home),
            NavDestinationItem(ROUTE_FAVORITES, MainTab.FAVORITES, strings.navFavorites, Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder),
            NavDestinationItem(ROUTE_PLANNER, MainTab.PLANNER, strings.navPlanner, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
            NavDestinationItem(ROUTE_SHOPPING, MainTab.SHOPPING, strings.navShopping, Icons.Rounded.ShoppingBag, Icons.Outlined.ShoppingBag)
        )
    }

    val showTopLevelChrome = currentRoute in setOf(ROUTE_HOME, ROUTE_FAVORITES, ROUTE_PLANNER, ROUTE_SHOPPING)

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showTopLevelChrome && !useRail) {
                    NavigationBar(modifier = Modifier.testTag("bottom_nav_bar")) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${item.route}")
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (currentRoute == ROUTE_HOME || currentRoute == ROUTE_FAVORITES) {
                    FloatingActionButton(
                        onClick = { navController.navigate(ROUTE_ADD_RECIPE) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_recipe")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = strings.addRecipeTitle)
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelChrome && useRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_HOME) {
                        HomeScreen(
                            chefName = chefName,
                            language = language,
                            strings = strings,
                            recipes = filteredRecipes,
                            searchQuery = searchQuery,
                            selectedCategory = selectedCategory,
                            favoritesOnly = false,
                            onLanguageSelected = viewModel::setLanguage,
                            onSearchQueryChange = viewModel::setSearchQuery,
                            onCategorySelected = viewModel::setSelectedCategory,
                            onOpenVoice = { showVoiceSheet = true },
                            onOpenSubstitution = {
                                viewModel.resetSubstitutionState()
                                substitutionSeedIngredient = "Ghee"
                            },
                            onRecipeClick = { id -> navController.navigate("$ROUTE_DETAIL/$id") },
                            onToggleFavorite = viewModel::toggleFavorite,
                            onSignOut = viewModel::signOut
                        )
                    }

                    composable(ROUTE_FAVORITES) {
                        HomeScreen(
                            chefName = chefName,
                            language = language,
                            strings = strings,
                            recipes = filteredRecipes,
                            searchQuery = searchQuery,
                            selectedCategory = selectedCategory,
                            favoritesOnly = true,
                            onLanguageSelected = viewModel::setLanguage,
                            onSearchQueryChange = viewModel::setSearchQuery,
                            onCategorySelected = viewModel::setSelectedCategory,
                            onOpenVoice = { showVoiceSheet = true },
                            onOpenSubstitution = {
                                viewModel.resetSubstitutionState()
                                substitutionSeedIngredient = "Ghee"
                            },
                            onRecipeClick = { id -> navController.navigate("$ROUTE_DETAIL/$id") },
                            onToggleFavorite = viewModel::toggleFavorite,
                            onSignOut = viewModel::signOut
                        )
                    }

                    composable(ROUTE_PLANNER) {
                        MealPlannerScreen(
                            language = language,
                            strings = strings,
                            recipes = allRecipes,
                            mealPlans = mealPlans,
                            onAssignMeal = viewModel::addMealPlan,
                            onRemoveMeal = viewModel::removeMealPlan,
                            onRecipeClick = { id -> navController.navigate("$ROUTE_DETAIL/$id") },
                            onGenerateShoppingList = {
                                viewModel.generateShoppingListFromPlanner { count ->
                                    navigateToTab(ROUTE_SHOPPING)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("${strings.shoppingTitle}: $count")
                                    }
                                }
                            }
                        )
                    }

                    composable(ROUTE_SHOPPING) {
                        ShoppingListScreen(
                            language = language,
                            strings = strings,
                            items = shoppingItems,
                            onToggleItem = viewModel::toggleShoppingItem,
                            onAddCustomItem = viewModel::addCustomShoppingItem,
                            onClearChecked = viewModel::clearCheckedShoppingItems
                        )
                    }

                    composable(ROUTE_ADD_RECIPE) {
                        AddRecipeScreen(
                            strings = strings,
                            onBack = { navController.popBackStack() },
                            onSaveRecipe = { title, region, desc, cat, prep, cook, servings, imgKey, ings, steps ->
                                viewModel.addCustomRecipe(
                                    title = title,
                                    region = region,
                                    description = desc,
                                    categoryKey = cat,
                                    prepMinutes = prep,
                                    cookMinutes = cook,
                                    servings = servings,
                                    imageKey = imgKey,
                                    ingredients = ings,
                                    steps = steps
                                ) { newId ->
                                    navController.popBackStack()
                                    navController.navigate("$ROUTE_DETAIL/$newId")
                                }
                            }
                        )
                    }

                    composable(
                        route = "$ROUTE_DETAIL/{recipeId}",
                        arguments = listOf(navArgument("recipeId") { type = NavType.LongType })
                    ) { entry ->
                        val recipeId = entry.arguments?.getLong("recipeId") ?: 0L
                        val recipe by viewModel.observeRecipe(recipeId).collectAsStateWithLifecycle(initialValue = null)
                        recipe?.let { currentRecipe ->
                            RecipeDetailScreen(
                                recipe = currentRecipe,
                                language = language,
                                strings = strings,
                                timerTotalSeconds = timerTotalSeconds,
                                timerRemainingSeconds = timerRemainingSeconds,
                                timerRunning = timerRunning,
                                timerLabel = timerLabel,
                                onBack = { navController.popBackStack() },
                                onToggleFavorite = { viewModel.toggleFavorite(currentRecipe) },
                                onAddToShopping = { viewModel.addRecipeToShoppingList(currentRecipe) },
                                onAssignToMealPlan = { day, slot -> viewModel.addMealPlan(day, slot, currentRecipe) },
                                onSubstituteIngredient = { ingName ->
                                    viewModel.resetSubstitutionState()
                                    substitutionSeedIngredient = ingName
                                },
                                onStartTimer = viewModel::startTimer,
                                onToggleTimerPause = viewModel::toggleTimerPauseResume,
                                onAddMinute = viewModel::addOneMinuteToTimer,
                                onResetTimer = viewModel::stopAndResetTimer
                            )
                        }
                    }
                }
            }
        }
    }

    if (showVoiceSheet) {
        VoiceCommandSheet(
            language = language,
            strings = strings,
            onDismiss = { showVoiceSheet = false },
            onCommandRecognized = { spoken ->
                showVoiceSheet = false
                val action = viewModel.processVoiceCommand(spoken)
                when {
                    action.openAddRecipe -> navController.navigate(ROUTE_ADD_RECIPE)
                    action.openSubstitutionFor != null -> {
                        viewModel.resetSubstitutionState()
                        substitutionSeedIngredient = action.openSubstitutionFor
                    }
                    action.targetTab == MainTab.HOME -> navigateToTab(ROUTE_HOME)
                    action.targetTab == MainTab.FAVORITES -> navigateToTab(ROUTE_FAVORITES)
                    action.targetTab == MainTab.PLANNER -> navigateToTab(ROUTE_PLANNER)
                    action.targetTab == MainTab.SHOPPING -> navigateToTab(ROUTE_SHOPPING)
                }
                scope.launch {
                    snackbarHostState.showSnackbar("Voice: \"${action.transcript}\"")
                }
            }
        )
    }

    substitutionSeedIngredient?.let { seedIng ->
        SubstitutionBottomSheet(
            initialIngredient = seedIng,
            strings = strings,
            uiState = substitutionState,
            onLookup = { query -> viewModel.lookupSubstitution(query) },
            onDismiss = { substitutionSeedIngredient = null }
        )
    }
}
