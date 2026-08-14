// --- Add this inside your existing Activity/Fragment that owns the todo list ---
//
// Assumes:
//   - You have a master list: private val allTodos: MutableList<Todo> = mutableListOf(...)
//   - You have an adapter instance: private lateinit var todoAdapter: TodoAdapter
//   - Your layout has a SearchView with id `searchViewTodos` (add this to your XML — see below)
//
// Requires (in module build.gradle, if not already present):
//   implementation "androidx.appcompat:appcompat:1.7.0"   // for SearchView
//
// If you're doing debounce without coroutines, swap the Handler-based version at the bottom.

import androidx.appcompat.widget.SearchView
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope // for Activity; use viewLifecycleOwner.lifecycleScope in a Fragment

private var searchDebounceJob: Job? = null
private val SEARCH_DEBOUNCE_MS = 300L

/**
 * Filters [allTodos] by title, case-insensitive, ignoring leading/trailing whitespace.
 * Empty/blank query returns the full list.
 */
private fun filterTodos(query: String): List<Todo> {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return allTodos

    return allTodos.filter { todo ->
        todo.title.contains(trimmed, ignoreCase = true)
    }
}

/**
 * Applies a filtered list to the adapter and toggles empty-state UI.
 * Wire `emptyStateView` / `recyclerView` to your actual view IDs.
 */
private fun applySearch(query: String) {
    val results = filterTodos(query)
    todoAdapter.submitList(results)

    val isEmpty = results.isEmpty()
    emptyStateView.visibility = if (isEmpty) android.view.View.VISIBLE else android.view.View.GONE
    recyclerView.visibility = if (isEmpty) android.view.View.GONE else android.view.View.VISIBLE
}

/**
 * Call this once in onCreate() / onViewCreated(), after the adapter is set up.
 */
private fun setupTodoSearch() {
    searchViewTodos.setOnQueryTextListener(object : SearchView.OnQueryTextListener {

        // Search button / keyboard "search" action -> filter immediately, no debounce.
        override fun onQueryTextSubmit(query: String?): Boolean {
            searchDebounceJob?.cancel()
            applySearch(query.orEmpty())
            return true
        }

        // Live typing -> debounce so we don't re-filter on every keystroke.
        override fun onQueryTextChange(newText: String?): Boolean {
            searchDebounceJob?.cancel()
            searchDebounceJob = lifecycleScope.launch {
                delay(SEARCH_DEBOUNCE_MS)
                applySearch(newText.orEmpty())
            }
            return true
        }
    })

    // Optional: restore full list when the SearchView is closed (X button).
    searchViewTodos.setOnCloseListener {
        searchDebounceJob?.cancel()
        applySearch("")
        false
    }
}

/*
 * --- If your project doesn't use coroutines, use this Handler-based debounce instead ---
 *
 * private val searchHandler = android.os.Handler(android.os.Looper.getMainLooper())
 * private val searchRunnable = Runnable { }
 *
 * override fun onQueryTextChange(newText: String?): Boolean {
 *     searchHandler.removeCallbacksAndMessages(null)
 *     searchHandler.postDelayed({ applySearch(newText.orEmpty()) }, SEARCH_DEBOUNCE_MS)
 *     return true
 * }
 */
