package com.example.todoapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class InMemoryTodoRepositoryTest {
    @Test
    fun `add trims and lists a todo`() {
        val repository = InMemoryTodoRepository()

        val added = repository.add("  Buy milk  ")

        assertEquals("Buy milk", added.title)
        assertEquals(listOf(added), repository.list())
    }

    @Test
    fun `add rejects a blank todo`() {
        val repository = InMemoryTodoRepository()

        assertThrows(IllegalArgumentException::class.java) { repository.add("   ") }
    }

    @Test
    fun `delete removes the matching todo only`() {
        val repository = InMemoryTodoRepository()
        val first = repository.add("First")
        val second = repository.add("Second")

        assertTrue(repository.delete(first.id))
        assertEquals(listOf(second), repository.list())
        assertFalse(repository.delete(first.id))
    }

    @Test
    fun `list cannot mutate repository state`() {
        val repository = InMemoryTodoRepository()
        repository.add("Keep me")

        val snapshot = repository.list()
        repository.add("New item")

        assertEquals(1, snapshot.size)
        assertEquals(2, repository.list().size)
    }
}

