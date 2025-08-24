package com.myproject.recipes.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.myproject.recipes.data.net.RecipeSummary
import com.myproject.recipes.data.net.RecipeInfo

@Composable
fun App(viewModel: RecipesViewModel) {
    val state      = viewModel.state.collectAsState().value
    val list       = viewModel.list.collectAsState().value
    val detail     = viewModel.detail.collectAsState().value
    val favorites  = viewModel.favorites.collectAsState().value
    val savedItems = viewModel.favoriteItems.collectAsState().value

    var query by remember { mutableStateOf(TextFieldValue("")) }
    var diet  by remember { mutableStateOf<String?>(null) }   // e.g., "vegetarian"
    var type  by remember { mutableStateOf<String?>(null) }   // e.g., "dessert"

    // Keep the selected tab across recompositions/process death.
    var selectedTab by rememberSaveable { mutableStateOf(0) } // 0 = Discover, 1 = Saved

    // If a detail is loaded, show the details screen
    if (detail != null) {
        RecipeDetailScreen(
            info = detail,
            isFavorite = favorites.contains(detail.id),
            onToggleFavorite = {
                viewModel.toggleFavorite(
                    RecipeSummary(detail.id, detail.title, detail.image)
                )
            },
            onBack = { viewModel.clearDetail() }
        )
        return
    }

    Column(Modifier.fillMaxSize()) {

        /* ----------- Tabs ----------- */
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Discover") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Saved") }
            )
        }

        /* ----------- Content ----------- */
        when (selectedTab) {
            // DISCOVER (search/list)
            0 -> DiscoverSection(
                state = state,
                list = list,
                query = query,
                onQueryChange = { query = it },
                diet = diet,
                onToggleDiet = { diet = if (diet == "vegetarian") null else "vegetarian" },
                type = type,
                onToggleType = { type = if (type == "dessert") null else "dessert" },
                onSearch = { viewModel.search(query.text.ifBlank { null }, diet, type) },
                isFavorite = { id -> favorites.contains(id) },
                onOpen = { id -> viewModel.loadDetail(id) },
                onToggleFavorite = { viewModel.toggleFavorite(it) }
            )

            // SAVED (favorites list)
            1 -> SavedSection(
                items = savedItems,
                onOpen = { id -> viewModel.loadDetail(id) },
                onToggleFavorite = { viewModel.toggleFavorite(it) }
            )
        }
    }
}

/* ---------- Discover tab UI ---------- */
@Composable
private fun DiscoverSection(
    state: UiState,
    list: List<RecipeSummary>,
    query: TextFieldValue,
    onQueryChange: (TextFieldValue) -> Unit,
    diet: String?,
    onToggleDiet: () -> Unit,
    type: String?,
    onToggleType: () -> Unit,
    onSearch: () -> Unit,
    isFavorite: (Int) -> Boolean,
    onOpen: (Int) -> Unit,
    onToggleFavorite: (RecipeSummary) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Recipe Finder", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text("Search recipes") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))
        Row {
            FilterToggleChip(
                label = "Vegetarian",
                selected = diet == "vegetarian",
                onClick = onToggleDiet
            )
            Spacer(Modifier.width(8.dp))
            FilterToggleChip(
                label = "Dessert",
                selected = type == "dessert",
                onClick = onToggleType
            )
        }

        Spacer(Modifier.height(8.dp))
        Button(onClick = onSearch) { Text("Search") }

        Spacer(Modifier.height(8.dp))
        when (state) {
            UiState.Loading -> LinearProgressIndicator(Modifier.fillMaxWidth())
            is UiState.Error -> Text("Error: ${state.msg}", color = MaterialTheme.colorScheme.error)
            UiState.Idle -> {}
        }

        Spacer(Modifier.height(8.dp))
        LazyColumn {
            items(list) { r ->
                RecipeRow(
                    summary = r,
                    isFavorite = isFavorite(r.id),
                    onOpen = { onOpen(r.id) },
                    onToggleFavorite = { onToggleFavorite(r) }
                )
            }
        }
    }
}

/* ---------- Saved tab UI ---------- */
@Composable
private fun SavedSection(
    items: List<RecipeSummary>,
    onOpen: (Int) -> Unit,
    onToggleFavorite: (RecipeSummary) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Saved Recipes", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))

        if (items.isEmpty()) {
            Text(
                "You haven’t saved anything yet.\nTap “Save” on any recipe to keep it here.",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            LazyColumn {
                items(items) { r ->
                    RecipeRow(
                        summary = r,
                        isFavorite = true,
                        onOpen = { onOpen(r.id) },
                        onToggleFavorite = { onToggleFavorite(r) }
                    )
                }
            }
        }
    }
}

/* ---------- Row item ---------- */
@Composable
private fun RecipeRow(
    summary: RecipeSummary,
    isFavorite: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    ElevatedCard(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onOpen() }
    ) {
        Row(Modifier.padding(12.dp)) {
            AsyncImage(
                model = summary.imageUrl,
                contentDescription = summary.title,
                modifier = Modifier.size(72.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(summary.title ?: "Untitled Recipe", style = MaterialTheme.typography.titleMedium)
                Row {
                    TextButton(onClick = onOpen) { Text("View") }
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = onToggleFavorite) {
                        Text(if (isFavorite) "Unsave" else "Save")
                    }
                }
            }
        }
    }
}

/* ---------- Simple toggle chip (no icons dependency) ---------- */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterToggleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    AssistChip(
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = if (selected) ({ Text("✓") }) else null,
        colors = AssistChipDefaults.assistChipColors(
            containerColor = if (selected)
                MaterialTheme.colorScheme.secondaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant
        )
    )
}

/* ---------- Details screen with Ingredients + Instructions ---------- */
@Composable
private fun RecipeDetailScreen(
    info: RecipeInfo,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit
) {
    val scroll = rememberScrollState()

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scroll)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(info.title ?: "Recipe", style = MaterialTheme.typography.headlineSmall)
            TextButton(onClick = onBack) { Text("Back") }
        }

        Spacer(Modifier.height(8.dp))
        AsyncImage(
            model = info.image,
            contentDescription = info.title,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 160.dp)
        )

        Spacer(Modifier.height(8.dp))
        Row {
            info.readyInMinutes?.let {
                AssistChip(onClick = {}, label = { Text("$it min") })
                Spacer(Modifier.width(8.dp))
            }
            info.servings?.let {
                AssistChip(onClick = {}, label = { Text("$it servings") })
            }
        }

        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onToggleFavorite) {
            Text(if (isFavorite) "Unsave" else "Save")
        }

        // Summary (HTML → text)
        info.summary
            ?.let { stripHtml(it) }
            ?.takeIf { it.isNotBlank() }
            ?.also {
                Spacer(Modifier.height(12.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }

        // Ingredients
        val ingredients = info.extendedIngredients.orEmpty()
        if (ingredients.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Text("Ingredients", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            ingredients.forEach { ing ->
                val line = ing.originalText
                    ?: buildString {
                        if (ing.amount != null) append(ing.amount.trimTrailingZeros()).append(' ')
                        if (!ing.unit.isNullOrBlank()) append(ing.unit).append(' ')
                        append(ing.name ?: "")
                    }.trim()
                Text("• $line", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
            }
        }

        // Instructions (first block)
        val steps = info.analyzedInstructions
            ?.firstOrNull()
            ?.steps
            .orEmpty()

        if (steps.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Text("Instructions", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            steps.forEach { s ->
                val n = s.number ?: 0
                val txt = s.step?.let { stripHtml(it) }.orEmpty()
                Text("$n. $txt", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

/* ---------- Small helpers ---------- */
private fun stripHtml(html: String): String =
    html.replace(Regex("<[^>]*>"), "")
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .trim()

private fun Double.trimTrailingZeros(): String {
    val s = toString()
    return if (s.contains('.')) s.trimEnd('0').trimEnd('.') else s
}
