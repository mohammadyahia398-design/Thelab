package com.marlin.codelibrary.undoredo

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HistoryEngineTest {
    private data class DeltaCommand(
        val delta: Int,
        override val timestampMillis: Long? = null,
        override val label: String = "Change value",
    ) : DocumentCommand<Int> {
        override val mergeKey: String = "value"

        override fun apply(document: Int): Int = document + delta
        override fun revert(document: Int): Int = document - delta

        override fun mergeWith(next: DocumentCommand<Int>): DocumentCommand<Int>? =
            (next as? DeltaCommand)?.let {
                copy(delta = delta + it.delta, timestampMillis = it.timestampMillis)
            }
    }

    @Test
    fun executeUndoAndRedoRestoreExactSnapshots() {
        val initial = HistoryState(document = 10)
        val executed = assertIs<HistoryResult.Success<Int>>(
            HistoryEngine.execute(initial, DeltaCommand(5)),
        ).state
        assertEquals(15, executed.document)
        assertTrue(executed.canUndo)
        assertFalse(executed.canRedo)

        val undone = assertIs<HistoryResult.Success<Int>>(HistoryEngine.undo(executed)).state
        assertEquals(10, undone.document)
        assertFalse(undone.canUndo)
        assertTrue(undone.canRedo)

        val redone = assertIs<HistoryResult.Success<Int>>(HistoryEngine.redo(undone)).state
        assertEquals(15, redone.document)
        assertTrue(redone.canUndo)
        assertFalse(redone.canRedo)
    }

    @Test
    fun newCommandAfterUndoClearsRedoHistory() {
        val first = assertIs<HistoryResult.Success<Int>>(
            HistoryEngine.execute(HistoryState(0), DeltaCommand(2)),
        ).state
        val undone = assertIs<HistoryResult.Success<Int>>(HistoryEngine.undo(first)).state
        val branched = assertIs<HistoryResult.Success<Int>>(
            HistoryEngine.execute(undone, DeltaCommand(7)),
        ).state

        assertEquals(7, branched.document)
        assertFalse(branched.canRedo)
    }

    @Test
    fun compatibleCommandsMergeWithinConfiguredWindow() {
        val policy = HistoryPolicy(maxEntries = 10, mergeWindowMillis = 300)
        val first = assertIs<HistoryResult.Success<Int>>(
            HistoryEngine.execute(HistoryState(0), DeltaCommand(2, timestampMillis = 100), policy),
        ).state
        val second = assertIs<HistoryResult.Success<Int>>(
            HistoryEngine.execute(first, DeltaCommand(3, timestampMillis = 350), policy),
        ).state

        assertEquals(5, second.document)
        assertEquals(1, second.undoStack.size)
        val undone = assertIs<HistoryResult.Success<Int>>(HistoryEngine.undo(second)).state
        assertEquals(0, undone.document)
    }

    @Test
    fun commandsOutsideMergeWindowRemainSeparate() {
        val policy = HistoryPolicy(maxEntries = 10, mergeWindowMillis = 100)
        val first = assertIs<HistoryResult.Success<Int>>(
            HistoryEngine.execute(HistoryState(0), DeltaCommand(1, timestampMillis = 10), policy),
        ).state
        val second = assertIs<HistoryResult.Success<Int>>(
            HistoryEngine.execute(first, DeltaCommand(1, timestampMillis = 500), policy),
        ).state
        assertEquals(2, second.undoStack.size)
    }

    @Test
    fun historyIsBoundedByMaximumEntryCount() {
        val policy = HistoryPolicy(maxEntries = 2)
        var state = HistoryState(document = 0)
        repeat(4) { state = assertIs<HistoryResult.Success<Int>>(
            HistoryEngine.execute(state, DeltaCommand(1), policy),
        ).state }

        assertEquals(4, state.document)
        assertEquals(2, state.undoStack.size)
        val once = assertIs<HistoryResult.Success<Int>>(HistoryEngine.undo(state)).state
        val twice = assertIs<HistoryResult.Success<Int>>(HistoryEngine.undo(once)).state
        assertEquals(2, twice.document)
        assertFalse(twice.canUndo)
    }

    @Test
    fun compositeCommandAppliesForwardAndRevertsInReverseOrder() {
        val plusTwo = DeltaCommand(2)
        val plusFive = DeltaCommand(5)
        val transaction = HistoryEngine.transaction("Batch", listOf(plusTwo, plusFive))
        assertTrue(transaction != null)
        val command = transaction!!
        assertEquals(17, command.apply(10))
        assertEquals(10, command.revert(17))
    }

    @Test
    fun markSavedAndUndoTrackDirtyStateBySnapshotEquality() {
        val changed = assertIs<HistoryResult.Success<Int>>(
            HistoryEngine.execute(HistoryState(4), DeltaCommand(6)),
        ).state
        assertTrue(changed.isDirty)

        val saved = HistoryEngine.markSaved(changed)
        assertFalse(saved.isDirty)
        val undone = assertIs<HistoryResult.Success<Int>>(HistoryEngine.undo(saved)).state
        assertTrue(undone.isDirty)
        val redone = assertIs<HistoryResult.Success<Int>>(HistoryEngine.redo(undone)).state
        assertFalse(redone.isDirty)
    }

    @Test
    fun emptyUndoAndRedoAreSafeNoOps() {
        val state = HistoryState(document = "unchanged")
        assertEquals(state, assertIs<HistoryResult.Success<String>>(HistoryEngine.undo(state)).state)
        assertEquals(state, assertIs<HistoryResult.Success<String>>(HistoryEngine.redo(state)).state)
        assertNull(HistoryEngine.transaction(" ", listOf(DeltaCommand(1))))
        assertNull(HistoryEngine.transaction("Empty", emptyList()))
    }

    @Test
    fun invalidPolicyAndBlankCommandLabelAreRejected() {
        kotlin.test.assertFailsWith<IllegalArgumentException> { HistoryPolicy(maxEntries = 0) }
        kotlin.test.assertFailsWith<IllegalArgumentException> { HistoryPolicy(mergeWindowMillis = -1) }

        val result = HistoryEngine.execute(HistoryState(0), DeltaCommand(1, label = " "))
        assertIs<HistoryResult.Failure>(result)
    }
}
