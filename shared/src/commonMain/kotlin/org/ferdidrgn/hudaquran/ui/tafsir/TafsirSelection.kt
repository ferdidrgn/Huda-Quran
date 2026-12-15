package org.ferdidrgn.hudaquran.ui.tafsir

import org.ferdidrgn.hudaquran.domain.model.Tafsir

/** Resolve removed translation-only editions against the current commentary catalogue. */
internal fun selectTafsirEdition(editions: List<Tafsir>, savedId: String): Tafsir? =
    editions.firstOrNull { it.identifier == savedId } ?: editions.firstOrNull()
