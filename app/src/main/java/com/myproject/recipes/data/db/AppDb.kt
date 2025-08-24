package com.myproject.recipes.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [RecipeEntity::class], version = 1, exportSchema = false)
abstract class AppDb : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao

    companion object {
        fun create(ctx: Context) =
            Room.databaseBuilder(ctx, AppDb::class.java, "recipes.db").build()
    }
}
