// --- Add this inside your existing TodoAdapter class ---
//
// Assumes your adapter already has something like:
//   class TodoAdapter(private var todos: MutableList<Todo>) :
//       RecyclerView.Adapter<TodoAdapter.TodoViewHolder>() { ... }
//
// If your backing list field is named differently, rename `todos` below to match.

/**
 * Replaces the currently displayed list with [newList] (e.g. search results),
 * diffing against the current list so only changed rows animate/rebind.
 */
fun submitList(newList: List<Todo>) {
    val diffCallback = TodoDiffCallback(todos, newList)
    val diffResult = androidx.recyclerview.widget.DiffUtil.calculateDiff(diffCallback)

    todos.clear()
    todos.addAll(newList)
    diffResult.dispatchUpdatesTo(this)
}
