package com.myproject.recipes.data.net

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/* ---------- List / search ---------- */

@JsonClass(generateAdapter = true)
data class RecipeSummary(
    val id: Int,
    val title: String?,
    @Json(name = "image") val imageUrl: String? = null
)

@JsonClass(generateAdapter = true)
data class ComplexSearchResponse(
    // make this NON-null so repository can return List<RecipeSummary> safely
    val results: List<RecipeSummary> = emptyList(),
    val totalResults: Int = 0
)

/* ---------- Details ---------- */

@JsonClass(generateAdapter = true)
data class Ingredient(
    val id: Int? = null,
    val name: String? = null,
    val amount: Double? = null,
    val unit: String? = null,
    @Json(name = "original") val originalText: String? = null
)

@JsonClass(generateAdapter = true)
data class InstructionStep(
    val number: Int? = null,
    val step: String? = null
)

@JsonClass(generateAdapter = true)
data class AnalyzedInstruction(
    val name: String? = null,
    val steps: List<InstructionStep> = emptyList()
)

@JsonClass(generateAdapter = true)
data class RecipeInfo(
    val id: Int,
    val title: String?,
    val readyInMinutes: Int? = null,
    val servings: Int? = null,
    val image: String? = null,
    val vegetarian: Boolean? = null,
    val vegan: Boolean? = null,
    val glutenFree: Boolean? = null,
    val dairyFree: Boolean? = null,

    // What you see as a paragraph is HTML:
    val summary: String? = null,

    // New: full ingredient lines and analyzed steps
    val extendedIngredients: List<Ingredient>? = null,
    val analyzedInstructions: List<AnalyzedInstruction>? = null
)

/* ---------- API ---------- */

interface SpoonApi {
    // https://api.spoonacular.com/recipes/complexSearch
    @GET("recipes/complexSearch")
    suspend fun searchRecipes(
        @Query("query") query: String? = null,
        @Query("diet") diet: String? = null,     // e.g. vegetarian, vegan
        @Query("type") type: String? = null,     // e.g. dessert, main course
        @Query("addRecipeInformation") addInfo: Boolean = true,
        @Query("number") number: Int = 20
    ): ComplexSearchResponse

    // https://api.spoonacular.com/recipes/{id}/information
    @GET("recipes/{id}/information")
    suspend fun getRecipe(@Path("id") id: Int): RecipeInfo
}
