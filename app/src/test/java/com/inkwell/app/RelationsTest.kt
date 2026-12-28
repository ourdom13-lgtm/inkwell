package com.inkwell.app

import com.inkwell.app.data.Book
import com.inkwell.app.data.Character
import com.inkwell.app.data.RelKind
import com.inkwell.app.data.Relation
import com.inkwell.app.data.RelationLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The tree layout is the part of the relationships feature that can be wrong in ways
 * you only notice on a real family: a child above a parent, two people on the same
 * spot, an accidental cycle hanging the screen.
 */
class RelationsTest {

    private fun person(name: String) = Character(name = name)

    @Test
    fun aChildSitsBelowItsParent() {
        val parent = person("Mother")
        val child = person("Sopheak")
        val book = Book(
            title = "T",
            characters = listOf(parent, child),
            relations = listOf(
                Relation(fromId = parent.id, toId = child.id, kind = RelKind.Parent)
            )
        )
        val nodes = RelationLayout.tree(book).associateBy { it.character.name }
        assertTrue(nodes.getValue("Sopheak").y > nodes.getValue("Mother").y)
        assertEquals(0, nodes.getValue("Mother").generation)
        assertEquals(1, nodes.getValue("Sopheak").generation)
    }

    @Test
    fun twoRootsShareTheTopRow() {
        val a = person("A")
        val b = person("B")
        val nodes = RelationLayout.tree(Book(title = "T", characters = listOf(a, b)))
        assertEquals(listOf(0, 0), nodes.map { it.generation })
        // and they do not sit on top of each other
        assertTrue(nodes[0].x != nodes[1].x)
    }

    @Test
    fun anAccidentalCycleSettlesInsteadOfGrowingForever() {
        val a = person("A")
        val b = person("B")
        val book = Book(
            title = "T",
            characters = listOf(a, b),
            relations = listOf(
                Relation(fromId = a.id, toId = b.id, kind = RelKind.Parent),
                Relation(fromId = b.id, toId = a.id, kind = RelKind.Parent)
            )
        )
        val nodes = RelationLayout.tree(book)
        assertEquals(2, nodes.size)
        // one of them ends up a row down; neither claims to be at row 400
        assertTrue(nodes.all { it.generation in 0..1 })
    }

    @Test
    fun deepFamilyKeepsEveryRowInOrder() {
        val grand = person("Grandmother")
        val parent = person("Mother")
        val child = person("Daughter")
        val book = Book(
            title = "T",
            characters = listOf(grand, parent, child),
            relations = listOf(
                Relation(fromId = grand.id, toId = parent.id, kind = RelKind.Parent),
                Relation(fromId = parent.id, toId = child.id, kind = RelKind.Parent)
            )
        )
        val byRow = RelationLayout.tree(book).sortedBy { it.generation }.map { it.character.name }
        assertEquals(listOf("Grandmother", "Mother", "Daughter"), byRow)
    }

    @Test
    fun linesToDeletedPeopleAreDropped() {
        val a = person("A")
        val book = Book(
            title = "T",
            characters = listOf(a),
            relations = listOf(
                Relation(fromId = a.id, toId = "ghost", kind = RelKind.Friend),
                Relation(fromId = a.id, toId = a.id, kind = RelKind.Other)
            )
        )
        assertEquals(0, RelationLayout.edges(book).size)
    }

    @Test
    fun nobodyOnTheTreeMeansNoTree() {
        assertTrue(RelationLayout.tree(Book(title = "Empty")).isEmpty())
    }
}
