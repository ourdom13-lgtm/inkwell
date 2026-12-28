package com.inkwell.app.data

import kotlinx.serialization.Serializable

/**
 * How two people are connected.
 *
 * `Parent` and `Mentor` have a direction ("A is parent of B"); the rest are the same
 * read either way, which the tree uses to avoid drawing the same line twice.
 */
@Serializable
enum class RelKind(val label: String, val directional: Boolean) {
    Parent("parent of", true),
    Sibling("sibling of", false),
    Married("married to", false),
    Lover("lover of", false),
    Friend("friend of", false),
    Rival("rival of", false),
    Mentor("mentor of", true),
    Other("related to", false)
}

@Serializable
data class Relation(
    val id: String = newId(),
    val fromId: String = "",
    val toId: String = "",
    val kind: RelKind = RelKind.Other,
    val note: String = ""
)

/** One person, placed. Coordinates are 0..1 so the view can be any size. */
data class TreeNode(
    val character: Character,
    val x: Float,
    val y: Float,
    val generation: Int
)

/**
 * Where everyone sits on the relationship tree.
 *
 * Generations come from the parent edges by relaxation rather than a depth-first walk,
 * because a family is not a tree in the data: two people can be each other's parent by
 * accident, and a story can have two roots. Relaxation converges and, with the guard
 * below, cannot run away on a cycle. Within a generation everyone is spread evenly, so
 * the result is stable as the writer adds people.
 *
 * Kept out of the UI so it can be tested, which is where the interesting failures are.
 */
object RelationLayout {

    fun tree(book: Book): List<TreeNode> {
        val people = book.characters
        if (people.isEmpty()) return emptyList()

        val generation = people.associate { it.id to 0 }.toMutableMap()
        val parentEdges = book.relations.filter { it.kind == RelKind.Parent }

        // Each pass pushes children at least one row below their parent. Bounded by the
        // number of people, so a cycle settles at one row per person instead of growing.
        repeat(people.size) {
            var moved = false
            parentEdges.forEach { edge ->
                val from = generation[edge.fromId] ?: return@forEach
                val to = generation[edge.toId] ?: return@forEach
                if (to <= from && from + 1 < people.size) {
                    generation[edge.toId] = from + 1
                    moved = true
                }
            }
            if (!moved) return@repeat
        }

        // Anything left behind its parent by a cycle is pulled to the bottom row rather
        // than pretending it is a root.
        val rows = people.groupBy { generation[it.id] ?: 0 }.toSortedMap()
        val rowCount = rows.size.coerceAtLeast(1)

        return rows.flatMap { (row, members) ->
            members.mapIndexed { index, person ->
                TreeNode(
                    character = person,
                    x = (index + 1f) / (members.size + 1f),
                    y = if (rowCount == 1) 0.5f else (row + 0.5f) / rowCount,
                    generation = row
                )
            }
        }
    }

    /**
     * The lines worth drawing: both ends still exist, and they are two different people.
     * A relation pointing at nobody is a line to nowhere, and one pointing at itself is
     * a line with nowhere to go.
     */
    fun edges(book: Book): List<Relation> =
        book.relations.filter { relation ->
            relation.fromId != relation.toId &&
                book.characters.any { it.id == relation.fromId } &&
                book.characters.any { it.id == relation.toId }
        }
}
