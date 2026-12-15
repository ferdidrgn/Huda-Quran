package org.ferdidrgn.hudaquran.ads

/**
 * LRU retention for single-owner SDK resources. Active views keep their lease even when the
 * cache is full, expired, or invalidated; only release permits destruction of those resources.
 */
internal class RetainedAdCache<V>(
    private val capacity: Int,
    private val isFresh: (V) -> Boolean,
    private val destroy: (V) -> Unit,
) {
    private class Entry<V>(val slotKey: String, val value: V, var owner: Any?, var reusable: Boolean = true)
    private val entries = mutableListOf<Entry<V>>()

    fun acquire(slotKey: String, owner: Any): V? {
        trim()
        val entry = entries.firstOrNull { it.slotKey == slotKey && it.owner == null && it.reusable } ?: return null
        entry.owner = owner
        entries.remove(entry)
        entries.add(entry)
        return entry.value
    }

    fun put(slotKey: String, owner: Any, value: V) {
        entries.add(Entry(slotKey, value, owner))
        trim()
    }

    fun release(owner: Any) {
        entries.filter { it.owner === owner }.forEach { it.owner = null }
        trim()
    }

    fun invalidate() {
        entries.forEach { it.reusable = false }
        trim()
    }

    private fun trim() {
        val iterator = entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (entry.owner == null && (!entry.reusable || !isFresh(entry.value))) {
                iterator.remove()
                destroy(entry.value)
            }
        }
        while (entries.size > capacity) {
            val idle = entries.firstOrNull { it.owner == null } ?: break
            entries.remove(idle)
            destroy(idle.value)
        }
    }
}
