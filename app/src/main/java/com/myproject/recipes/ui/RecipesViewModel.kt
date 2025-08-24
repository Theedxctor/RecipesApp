package com.myproject.recipes.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.myproject.recipes.data.RecipeRepository
import com.myproject.recipes.data.net.RecipeInfo
import com.myproject.recipes.data.net.RecipeSummary
import com.myproject.recipes.data.net.SpoonClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/* ---------- UI state ---------- */
sealed class UiState {
    data object Idle : UiState()
    data object Loading : UiState()
    data class Error(val msg: String) : UiState()
}

/* ---------- ViewModel ---------- */
class RecipesViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = RecipeRepository(SpoonClient.api)

    private val _state = MutableStateFlow<UiState>(UiState.Idle)
    val state: StateFlow<UiState> = _state

    private val _list = MutableStateFlow<List<RecipeSummary>>(emptyList())
    val list: StateFlow<List<RecipeSummary>> = _list

    // Keep favorites as a Set of IDs...
    private val _favorites = MutableStateFlow<Set<Int>>(emptySet())
    val favorites: StateFlow<Set<Int>> = _favorites

    // ...and also expose the actual saved items as a list for the Saved screen.
    private val _favoriteItems = MutableStateFlow<List<RecipeSummary>>(emptyList())
    val favoriteItems: StateFlow<List<RecipeSummary>> = _favoriteItems

    // Internal cache of last-known summaries for favorited ids
    private val savedMap = LinkedHashMap<Int, RecipeSummary>()  // preserves save order

    /** Search recipes with optional filters. */
    fun search(query: String?, diet: String?, type: String?) {
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                val results = repo.search(
                    query = query?.ifBlank { null },
                    diet  = diet?.ifBlank { null },
                    type  = type?.ifBlank { null },
                    number = 20
                )
                _list.value = results

                // Refresh cache info for any saved items that appear in new results
                results.forEach { r ->
                    if (_favorites.value.contains(r.id)) {
                        savedMap[r.id] = r
                    }
                }
                _favoriteItems.value = _favorites.value.mapNotNull { savedMap[it] }

                _state.value = UiState.Idle
            } catch (t: Throwable) {
                _state.value = UiState.Error(t.message ?: "Unknown error")
            }
        }
    }

    /** Fetch a single recipe’s details (use from a details screen). */
    suspend fun loadDetails(id: Int): RecipeInfo = repo.details(id)

    /** Load details and keep it in a StateFlow for the details screen. */
    private val _detail = MutableStateFlow<RecipeInfo?>(null)
    val detail: StateFlow<RecipeInfo?> = _detail
    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                _detail.value = repo.details(id)
                _state.value = UiState.Idle
            } catch (t: Throwable) {
                _state.value = UiState.Error(t.message ?: "Unknown error")
            }
        }
    }
    fun clearDetail() { _detail.value = null }

    /** Toggle favorite and keep both ID set and item list in sync. */
    fun toggleFavorite(summary: RecipeSummary) {
        val newSet = _favorites.value.toMutableSet()
        if (newSet.contains(summary.id)) {
            newSet.remove(summary.id)
            savedMap.remove(summary.id)
        } else {
            newSet.add(summary.id)
            savedMap[summary.id] = summary
        }
        _favorites.value = newSet
        _favoriteItems.value = newSet.mapNotNull { savedMap[it] }
    }
}