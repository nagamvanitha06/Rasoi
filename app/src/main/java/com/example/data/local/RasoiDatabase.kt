package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface RasoiDao {
    @Query("SELECT * FROM recipes ORDER BY isUserCreated DESC, id ASC")
    fun observeAllRecipes(): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE id = :id LIMIT 1")
    fun observeRecipeById(id: Long): Flow<RecipeEntity?>

    @Query("SELECT COUNT(*) FROM recipes")
    suspend fun getRecipeCount(): Int

    @Query("SELECT * FROM recipes WHERE id = :id LIMIT 1")
    suspend fun getRecipeByIdOnce(id: Long): RecipeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: RecipeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipes(recipes: List<RecipeEntity>)

    @Query("UPDATE recipes SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)

    @Query("DELETE FROM recipes WHERE id = :id")
    suspend fun deleteRecipe(id: Long)

    // Meal Plans
    @Query("SELECT * FROM meal_plans ORDER BY dayIndex ASC, id ASC")
    fun observeMealPlans(): Flow<List<MealPlanEntity>>

    @Query("SELECT * FROM meal_plans")
    suspend fun getMealPlansOnce(): List<MealPlanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealPlan(plan: MealPlanEntity): Long

    @Query("DELETE FROM meal_plans WHERE id = :id")
    suspend fun deleteMealPlanById(id: Long)

    @Query("DELETE FROM meal_plans")
    suspend fun clearMealPlans()

    // Shopping List
    @Query("SELECT * FROM shopping_items ORDER BY isChecked ASC, aisleKey ASC, id ASC")
    fun observeShoppingItems(): Flow<List<ShoppingItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShoppingItem(item: ShoppingItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShoppingItems(items: List<ShoppingItemEntity>)

    @Query("UPDATE shopping_items SET isChecked = :isChecked WHERE id = :id")
    suspend fun updateShoppingChecked(id: Long, isChecked: Boolean)

    @Query("DELETE FROM shopping_items WHERE isChecked = 1")
    suspend fun deleteCheckedShoppingItems()

    @Query("DELETE FROM shopping_items")
    suspend fun clearShoppingItems()
}

@Database(
    entities = [RecipeEntity::class, MealPlanEntity::class, ShoppingItemEntity::class],
    version = 1,
    exportSchema = false
)
abstract class RasoiDatabase : RoomDatabase() {
    abstract fun rasoiDao(): RasoiDao

    companion object {
        @Volatile
        private var INSTANCE: RasoiDatabase? = null

        fun getInstance(context: Context): RasoiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RasoiDatabase::class.java,
                    "rasoi_traditional_recipes.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
