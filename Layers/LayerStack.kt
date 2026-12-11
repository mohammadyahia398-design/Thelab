package com.marlin.codelibrary.layers

enum class LayerKind { CONTENT, GROUP }

enum class LayerBlendMode {
    NORMAL, MULTIPLY, SCREEN, OVERLAY, DARKEN, LIGHTEN,
    COLOR_DODGE, COLOR_BURN, HARD_LIGHT, SOFT_LIGHT,
    DIFFERENCE, EXCLUSION, HUE, SATURATION, COLOR, LUMINOSITY,
}

data class LayerEntry(
    val id: String,
    val name: String,
    val kind: LayerKind = LayerKind.CONTENT,
    val parentId: String? = null,
    val order: Int = 0,
    val visible: Boolean = true,
    val locked: Boolean = false,
    val opacity: Float = 1f,
    val blendMode: LayerBlendMode = LayerBlendMode.NORMAL,
) {
    init {
        require(id.isNotBlank())
        require(name.isNotBlank())
        require(opacity.isFinite() && opacity in 0f..1f)
        require(order >= 0)
    }
}

/**
 * Immutable, flat storage for a nested layer tree. Parent groups are referenced by stable IDs.
 * The order field is local to siblings; lower values render below higher values.
 */
class LayerStack private constructor(val entries: List<LayerEntry>) {
    init { validate(entries) }

    fun childrenOf(parentId: String? = null): List<LayerEntry> =
        entries.filter { it.parentId == parentId }.sortedBy { it.order }

    fun find(id: String): LayerEntry? = entries.firstOrNull { it.id == id }

    fun isEffectivelyVisible(id: String): Boolean {
        var current = find(id) ?: return false
        if (!current.visible) return false
        while (current.parentId != null) {
            current = find(current.parentId!!) ?: return false
            if (!current.visible) return false
        }
        return true
    }

    fun canEdit(id: String): Boolean {
        var current = find(id) ?: return false
        if (current.locked || !current.visible) return false
        while (current.parentId != null) {
            current = find(current.parentId!!) ?: return false
            if (current.locked || !current.visible) return false
        }
        return true
    }

    fun update(id: String, transform: (LayerEntry) -> LayerEntry): LayerStack =
        LayerStack(entries.map { if (it.id == id) transform(it) else it })

    fun rename(id: String, name: String): LayerStack {
        require(name.isNotBlank())
        return update(id) { it.copy(name = name.trim()) }
    }

    fun setVisibility(id: String, visible: Boolean) = update(id) { it.copy(visible = visible) }
    fun setLocked(id: String, locked: Boolean) = update(id) { it.copy(locked = locked) }
    fun setOpacity(id: String, opacity: Float): LayerStack {
        require(opacity.isFinite() && opacity in 0f..1f)
        return update(id) { it.copy(opacity = opacity) }
    }
    fun setBlendMode(id: String, mode: LayerBlendMode) = update(id) { it.copy(blendMode = mode) }

    /** Moves a layer/group within a sibling list. A group cannot be moved into its own subtree. */
    fun move(id: String, newParentId: String?, targetIndex: Int): LayerStack {
        val moving = find(id) ?: error("Unknown layer: $id")
        if (newParentId != null) {
            val parent = find(newParentId) ?: error("Unknown parent group: $newParentId")
            require(parent.kind == LayerKind.GROUP) { "Parent must be a group." }
        }
        require(newParentId != id && !isDescendant(newParentId, id)) {
            "A group cannot be moved into itself or one of its descendants."
        }

        val siblings = childrenOf(newParentId).filterNot { it.id == id }.toMutableList()
        require(targetIndex in 0..siblings.size)
        siblings.add(targetIndex, moving.copy(parentId = newParentId))
        val normalized = siblings.mapIndexed { index, entry -> entry.copy(order = index) }
        val untouched = entries.filter { it.parentId != newParentId && it.id != id }
        return LayerStack(untouched + normalized)
    }

    /** Removes a layer and all nested descendants. */
    fun removeSubtree(id: String): LayerStack {
        require(find(id) != null) { "Unknown layer: $id" }
        val removed = descendantsOf(id) + id
        return LayerStack(entries.filterNot { it.id in removed }.renumberSiblings())
    }

    fun renderOrder(): List<LayerEntry> {
        val result = mutableListOf<LayerEntry>()
        fun visit(parentId: String?) {
            childrenOf(parentId).forEach { layer ->
                if (isEffectivelyVisible(layer.id)) {
                    if (layer.kind == LayerKind.CONTENT) result += layer
                    else visit(layer.id)
                }
            }
        }
        visit(null)
        return result
    }

    private fun descendantsOf(id: String): Set<String> =
        childrenOf(id).flatMap { listOf(it.id) + descendantsOf(it.id) }.toSet()

    private fun isDescendant(candidateId: String?, ancestorId: String): Boolean {
        var current = candidateId ?: return false
        while (true) {
            if (current == ancestorId) return true
            current = find(current)?.parentId ?: return false
        }
    }

    private fun List<LayerEntry>.renumberSiblings(): List<LayerEntry> =
        groupBy { it.parentId }.values.flatMap { siblings ->
            siblings.sortedBy { it.order }.mapIndexed { index, entry -> entry.copy(order = index) }
        }

    companion object {
        fun create(entries: List<LayerEntry> = emptyList()): LayerStack = LayerStack(entries)

        private fun validate(entries: List<LayerEntry>) {
            require(entries.map { it.id }.toSet().size == entries.size) { "Layer IDs must be unique." }
            val byId = entries.associateBy { it.id }
            entries.forEach { layer ->
                if (layer.parentId != null) {
                    val parent = byId[layer.parentId] ?: error("Missing parent: ${layer.parentId}")
                    require(parent.kind == LayerKind.GROUP) { "Only groups can contain child layers." }
                    require(parent.id != layer.id)
                }
                var parentId = layer.parentId
                val visited = mutableSetOf(layer.id)
                while (parentId != null) {
                    require(visited.add(parentId)) { "Layer hierarchy contains a cycle." }
                    parentId = byId[parentId]?.parentId
                }
            }
            entries.groupBy { it.parentId }.values.forEach { siblings ->
                require(siblings.map { it.order }.toSet().size == siblings.size) {
                    "Sibling layer order values must be unique."
                }
            }
        }
    }
}
