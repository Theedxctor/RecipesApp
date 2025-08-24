package com.myproject.recipes.data

import com.myproject.recipes.data.net.RecipeInfo
import com.myproject.recipes.data.net.RecipeSummary
import com.myproject.recipes.data.net.SpoonApi

class RecipeRepository(private val api: SpoonApi) {

    /** Search recipes with optional filters. */
    suspend fun search(
        query: String? = null,
        diet: String? = null,
        type: String? = null,
        number: Int = 20
    ): List<RecipeSummary> {
        val q  = query?.trim().takeUnless { it.isNullOrEmpty() }
        val d  = diet?.trim().takeUnless { it.isNullOrEmpty() }
        val tp = type?.trim().takeUnless { it.isNullOrEmpty() }

        return try {
            val resp = api.searchRecipes(
                query = q,
                diet = d,
                type = tp,
                number = number,
                addInfo = true
            )
            resp.results ?: emptyList()  // ← handles nullable safely
        } catch (t: Throwable) {
            throw RuntimeException("Search failed: ${t.message}", t)
        }
    }

    /** Fetch full details for a single recipe. */
    suspend fun details(id: Int): RecipeInfo {
        return try {
            api.getRecipe(id)
        } catch (t: Throwable) {
            throw RuntimeException("Load recipe $id failed: ${t.message}", t)
        }
    }
}
