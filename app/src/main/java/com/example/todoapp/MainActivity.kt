package com.example.todoapp

import android.app.Activity
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var repository: TodoRepository
    private lateinit var todoInput: EditText
    private lateinit var todoList: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        repository = InMemoryTodoRepository(savedInstanceState.readTodos())
        setContentView(createContentView())
        renderTodos()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val items = repository.list()
        outState.putLongArray(KEY_IDS, items.map(TodoItem::id).toLongArray())
        outState.putStringArray(KEY_TITLES, items.map(TodoItem::title).toTypedArray())
    }

    private fun createContentView(): View {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24.dp, 32.dp, 24.dp, 24.dp)
            setBackgroundColor(getColor(R.color.background))
        }

        page.addView(TextView(this).apply {
            text = getString(R.string.screen_title)
            textSize = 30f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(getColor(R.color.text_primary))
        })

        val entryRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        todoInput = EditText(this).apply {
            hint = getString(R.string.todo_hint)
            maxLines = 1
            imeOptions = EditorInfo.IME_ACTION_DONE
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_DONE) addTodo() else false
            }
        }
        entryRow.addView(todoInput, LinearLayout.LayoutParams(0, 56.dp, 1f))
        entryRow.addView(Button(this).apply {
            text = getString(R.string.add_todo)
            setOnClickListener { addTodo() }
        })
        page.addView(
            entryRow,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = 20.dp
            },
        )

        todoList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        page.addView(
            ScrollView(this).apply { addView(todoList) },
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f).apply {
                topMargin = 16.dp
            },
        )

        return page
    }

    private fun addTodo(): Boolean {
        val title = todoInput.text.toString()
        if (title.isBlank()) {
            todoInput.error = getString(R.string.todo_required)
            return true
        }

        repository.add(title)
        todoInput.text.clear()
        todoInput.clearFocus()
        getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(todoInput.windowToken, 0)
        renderTodos()
        return true
    }

    private fun renderTodos() {
        todoList.removeAllViews()
        val items = repository.list()

        if (items.isEmpty()) {
            todoList.addView(TextView(this).apply {
                text = getString(R.string.empty_state)
                textSize = 16f
                gravity = Gravity.CENTER
                setTextColor(getColor(R.color.text_secondary))
                setPadding(0, 48.dp, 0, 0)
            })
            return
        }

        items.forEach { item -> todoList.addView(createTodoRow(item)) }
    }

    private fun createTodoRow(item: TodoItem): View = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(16.dp, 10.dp, 8.dp, 10.dp)
        setBackgroundColor(getColor(R.color.surface))

        addView(TextView(context).apply {
            text = item.title
            textSize = 18f
            setTextColor(getColor(R.color.text_primary))
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

        addView(Button(context).apply {
            text = "\u00d7"
            contentDescription = getString(R.string.delete_todo, item.title)
            setOnClickListener {
                repository.delete(item.id)
                renderTodos()
            }
        }, LinearLayout.LayoutParams(52.dp, 48.dp))
    }.also {
        it.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        ).apply { bottomMargin = 10.dp }
    }

    private val Int.dp: Int
        get() = (this * resources.displayMetrics.density).toInt()

    private fun Bundle?.readTodos(): List<TodoItem> {
        val ids = this?.getLongArray(KEY_IDS) ?: return emptyList()
        val titles = getStringArray(KEY_TITLES) ?: return emptyList()
        return ids.zip(titles.asIterable()) { id, title -> TodoItem(id, title) }
    }

    private companion object {
        const val KEY_IDS = "todo_ids"
        const val KEY_TITLES = "todo_titles"
    }
}

