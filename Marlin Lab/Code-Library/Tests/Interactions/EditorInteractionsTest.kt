package com.marlin.codelibrary.interactions

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EditorInteractionsTest {
    @Test fun callbackDefaultsAreSafeNoOps() {
        val callbacks = EditorInteractionCallbacks()
        callbacks.onTap(Offset.Zero)
        callbacks.onDragStart(Offset.Zero)
        callbacks.onDrag(
            PointerSample(Offset.Zero, Offset.Zero, 0.5f, PointerType.Touch),
            Offset.Zero,
        )
        callbacks.onDragEnd()
        callbacks.onDragCancel()
    }

    @Test fun tapCallbackReceivesExactPosition() {
        var received: Offset? = null
        val callbacks = EditorInteractionCallbacks(onTap = { received = it })
        val point = Offset(12f, 34f)
        callbacks.onTap(point)
        assertEquals(point, received)
    }

    @Test fun dragCallbacksPreservePointerSampleAndDelta() {
        var receivedSample: PointerSample? = null
        var receivedDelta: Offset? = null
        val callbacks = EditorInteractionCallbacks(onDrag = { sample, delta ->
            receivedSample = sample
            receivedDelta = delta
        })
        val sample = PointerSample(
            position = Offset(20f, 30f),
            previousPosition = Offset(15f, 25f),
            pressure = 0.7f,
            type = PointerType.Stylus,
        )
        val delta = Offset(5f, 5f)
        callbacks.onDrag(sample, delta)
        assertEquals(sample, receivedSample)
        assertEquals(delta, receivedDelta)
    }

    @Test fun dragEndAndCancelAreDistinctSignals() {
        val events = mutableListOf<String>()
        val callbacks = EditorInteractionCallbacks(
            onDragEnd = { events += "end" },
            onDragCancel = { events += "cancel" },
        )
        callbacks.onDragEnd()
        callbacks.onDragCancel()
        assertEquals(listOf("end", "cancel"), events)
    }

    @Test fun disabledModifierReturnsOriginalModifier() {
        val original = androidx.compose.ui.Modifier
        assertTrue(original.editorInteractions(EditorInteractionCallbacks(), enabled = false) === original)
    }
}
