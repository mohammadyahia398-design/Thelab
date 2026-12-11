package com.marlin.codelibrary.layers

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LayerStackTest {
    private fun content(id: String, parent: String? = null, order: Int = 0) =
        LayerEntry(id = id, name = id, parentId = parent, order = order)

    private fun group(id: String, parent: String? = null, order: Int = 0) =
        LayerEntry(id = id, name = id, kind = LayerKind.GROUP, parentId = parent, order = order)

    @Test
    fun creationRejectsDuplicateIdsMissingParentsAndNonGroupParents() {
        kotlin.test.assertFailsWith<IllegalArgumentException> {
            LayerStack.create(listOf(content("same"), content("same", order = 1)))
        }
        kotlin.test.assertFailsWith<IllegalStateException> {
            LayerStack.create(listOf(content("child", parent = "missing")))
        }
        kotlin.test.assertFailsWith<IllegalArgumentException> {
            LayerStack.create(listOf(content("parent"), content("child", parent = "parent")))
        }
    }

    @Test
    fun childrenAreReturnedInSiblingOrder() {
        val stack = LayerStack.create(
            listOf(content("third", order = 2), content("first", order = 0), content("second", order = 1)),
        )
        assertEquals(listOf("first", "second", "third"), stack.childrenOf().map { it.id })
    }

    @Test
    fun visibilityAndLockStatePropagateFromAncestorGroups() {
        val stack = LayerStack.create(
            listOf(group("group"), content("child", parent = "group")),
        )
        assertTrue(stack.isEffectivelyVisible("child"))
        assertTrue(stack.canEdit("child"))

        val hidden = stack.setVisibility("group", false)
        assertFalse(hidden.isEffectivelyVisible("child"))
        assertFalse(hidden.canEdit("child"))

        val locked = stack.setLocked("group", true)
        assertTrue(locked.isEffectivelyVisible("child"))
        assertFalse(locked.canEdit("child"))
    }

    @Test
    fun renderOrderFlattensVisibleGroupsInSiblingOrder() {
        val stack = LayerStack.create(
            listOf(
                content("back", order = 0),
                group("group", order = 1),
                content("inside-a", parent = "group", order = 0),
                content("inside-b", parent = "group", order = 1),
                content("front", order = 2),
                content("hidden", order = 3).copy(visible = false),
            ),
        )
        assertEquals(listOf("back", "inside-a", "inside-b", "front"), stack.renderOrder().map { it.id })
    }

    @Test
    fun movingLayerReparentsAndNormalizesTargetSiblingOrder() {
        val stack = LayerStack.create(
            listOf(
                group("group", order = 0),
                content("root", order = 1),
                content("inside", parent = "group", order = 0),
            ),
        )
        val moved = stack.move("root", newParentId = "group", targetIndex = 1)
        assertEquals(listOf("inside", "root"), moved.childrenOf("group").map { it.id })
        assertNull(moved.find("root")?.parentId?.takeIf { it.isBlank() })
        assertEquals("group", moved.find("root")?.parentId)
        assertEquals(1, moved.find("root")?.order)
    }

    @Test
    fun groupCannotMoveIntoItselfOrDescendant() {
        val stack = LayerStack.create(
            listOf(group("outer"), group("inner", parent = "outer"), content("leaf", parent = "inner")),
        )
        kotlin.test.assertFailsWith<IllegalArgumentException> {
            stack.move("outer", newParentId = "outer", targetIndex = 0)
        }
        kotlin.test.assertFailsWith<IllegalArgumentException> {
            stack.move("outer", newParentId = "inner", targetIndex = 0)
        }
    }

    @Test
    fun removingGroupRemovesItsEntireSubtree() {
        val stack = LayerStack.create(
            listOf(group("group"), group("nested", parent = "group"), content("leaf", parent = "nested"), content("root", order = 1)),
        )
        val remaining = stack.removeSubtree("group")
        assertEquals(listOf("root"), remaining.entries.map { it.id })
    }

    @Test
    fun updatesPreserveOriginalImmutableStack() {
        val original = LayerStack.create(listOf(content("layer")))
        val changed = original.rename("layer", "Artwork").setOpacity("layer", 0.4f)
            .setBlendMode("layer", LayerBlendMode.MULTIPLY)

        assertEquals("layer", original.find("layer")?.name)
        assertEquals(1f, original.find("layer")?.opacity)
        assertEquals("Artwork", changed.find("layer")?.name)
        assertEquals(0.4f, changed.find("layer")?.opacity)
        assertEquals(LayerBlendMode.MULTIPLY, changed.find("layer")?.blendMode)
    }

    @Test
    fun invalidOpacityAndSiblingOrdersAreRejected() {
        kotlin.test.assertFailsWith<IllegalArgumentException> {
            LayerEntry(id = "bad", name = "Bad", opacity = Float.NaN)
        }
        kotlin.test.assertFailsWith<IllegalArgumentException> {
            LayerStack.create(listOf(content("a", order = 0), content("b", order = 0)))
        }
    }

    @Test
    fun unknownLayerLookupIsSafeAndMutationFailsClearly() {
        val stack = LayerStack.create()
        assertNull(stack.find("missing"))
        assertFalse(stack.isEffectivelyVisible("missing"))
        assertFalse(stack.canEdit("missing"))
        val failure = kotlin.test.assertFailsWith<IllegalStateException> {
            stack.removeSubtree("missing")
        }
        assertTrue(failure.message.orEmpty().contains("Unknown layer"))
    }
}
