package com.myproject.recipes.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
    @Query("SELECT * FROM favorites ORDER BY title")
    fun favorites(): Flow<List<RecipeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: RecipeEntity)

    @Delete
    suspend fun delete(item: RecipeEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE id=:id)")
    suspend fun isFavorite(id: Int): Boolean
}
