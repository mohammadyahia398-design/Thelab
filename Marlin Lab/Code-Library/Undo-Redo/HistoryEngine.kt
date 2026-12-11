package com.marlin.codelibrary.undoredo

/** Commands capture immutable inputs and return new document snapshots. */
interface DocumentCommand<T> {
    val label: String
    val mergeKey: String? get() = null
    val timestampMillis: Long? get() = null
    fun apply(document: T): T
    fun revert(document: T): T
    fun mergeWith(next: DocumentCommand<T>): DocumentCommand<T>? = null
}

data class HistoryState<T>(
    val document: T,
    val undoStack: List<DocumentCommand<T>> = emptyList(),
    val redoStack: List<DocumentCommand<T>> = emptyList(),
    val revision: Long = 0L,
    val savedRevision: Long = 0L,
    val savedDocument: T = document,
) {
    val canUndo get() = undoStack.isNotEmpty()
    val canRedo get() = redoStack.isNotEmpty()
    /** Equality-based dirty tracking correctly becomes clean when redo restores the saved snapshot. */
    val isDirty get() = document != savedDocument
}

data class HistoryPolicy(val maxEntries: Int = 200, val mergeWindowMillis: Long = 500L) {
    init { require(maxEntries >= 1 && mergeWindowMillis >= 0L) }
}

sealed interface HistoryResult<out T> {
    data class Success<T>(val state: HistoryState<T>) : HistoryResult<T>
    data class Failure(val reason: String) : HistoryResult<Nothing>
}

object HistoryEngine {
    fun <T> execute(
        state: HistoryState<T>,
        command: DocumentCommand<T>,
        policy: HistoryPolicy = HistoryPolicy(),
    ): HistoryResult<T> {
        if (command.label.isBlank()) return HistoryResult.Failure("Command label must not be blank.")
        val nextDocument = try { command.apply(state.document) }
        catch (failure: Exception) {
            return HistoryResult.Failure("Command failed: " + (failure.message ?: failure::class.simpleName.orEmpty()))
        }

        val undo = state.undoStack.toMutableList()
        val previous = undo.lastOrNull()
        val previousTime = previous?.timestampMillis
        val currentTime = command.timestampMillis
        val canMerge = previous != null &&
            command.mergeKey != null && command.mergeKey == previous.mergeKey &&
            previousTime != null && currentTime != null &&
            currentTime >= previousTime &&
            currentTime - previousTime <= policy.mergeWindowMillis
        if (canMerge) {
            val merged = previous!!.mergeWith(command)
            if (merged != null) undo[undo.lastIndex] = merged else undo += command
        } else undo += command
        while (undo.size > policy.maxEntries) undo.removeAt(0)

        return HistoryResult.Success(
            state.copy(
                document = nextDocument,
                undoStack = undo,
                redoStack = emptyList(),
                revision = state.revision + 1,
            ),
        )
    }

    fun <T> undo(state: HistoryState<T>): HistoryResult<T> {
        val command = state.undoStack.lastOrNull() ?: return HistoryResult.Success(state)
        val document = try { command.revert(state.document) }
        catch (failure: Exception) {
            return HistoryResult.Failure("Undo failed: " + (failure.message ?: failure::class.simpleName.orEmpty()))
        }
        return HistoryResult.Success(
            state.copy(
                document = document,
                undoStack = state.undoStack.dropLast(1),
                redoStack = state.redoStack + command,
                revision = state.revision + 1,
            ),
        )
    }

    fun <T> redo(state: HistoryState<T>): HistoryResult<T> {
        val command = state.redoStack.lastOrNull() ?: return HistoryResult.Success(state)
        val document = try { command.apply(state.document) }
        catch (failure: Exception) {
            return HistoryResult.Failure("Redo failed: " + (failure.message ?: failure::class.simpleName.orEmpty()))
        }
        return HistoryResult.Success(
            state.copy(
                document = document,
                undoStack = state.undoStack + command,
                redoStack = state.redoStack.dropLast(1),
                revision = state.revision + 1,
            ),
        )
    }

    fun <T> markSaved(state: HistoryState<T>): HistoryState<T> =
        state.copy(savedRevision = state.revision, savedDocument = state.document)

    fun <T> clearHistory(state: HistoryState<T>): HistoryState<T> =
        state.copy(
            undoStack = emptyList(),
            redoStack = emptyList(),
            savedRevision = state.revision,
            savedDocument = state.document,
        )

    fun <T> transaction(label: String, commands: List<DocumentCommand<T>>): DocumentCommand<T>? =
        if (label.isBlank() || commands.isEmpty()) null else CompositeCommand(label, commands.toList())
}

data class CompositeCommand<T>(
    override val label: String,
    val commands: List<DocumentCommand<T>>,
) : DocumentCommand<T> {
    init { require(label.isNotBlank() && commands.isNotEmpty()) }

    override fun apply(document: T): T =
        commands.fold(document) { current, command -> command.apply(current) }

    override fun revert(document: T): T =
        commands.asReversed().fold(document) { current, command -> command.revert(current) }
}
