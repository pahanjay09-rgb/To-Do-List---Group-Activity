package com.example.todoapp

/**
 * In-memory implementation used by the foundation app.
 * A later branch can replace this with database-backed storage without changing the UI contract.
 */
class InMemoryTodoRepository(
    initialItems: List<TodoItem> = emptyList(),
) : TodoRepository {
    private val items = initialItems.toMutableList()
    private var nextId = (initialItems.maxOfOrNull { it.id } ?: 0L) + 1L

    override fun add(title: String): TodoItem {
        val normalizedTitle = title.trim()
        require(normalizedTitle.isNotEmpty()) { "Todo title cannot be blank" }

        return TodoItem(id = nextId++, title = normalizedTitle).also(items::add)
    }

    override fun list(): List<TodoItem> = items.toList()

    override fun delete(id: Long): Boolean = items.removeAll { it.id == id }
}

