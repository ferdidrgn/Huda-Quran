package org.ferdidrgn.hudaquran.ui.tafsir

import org.ferdidrgn.hudaquran.domain.model.Tafsir
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TafsirSelectionTest {
    private val commentary = Tafsir(identifier = "qp.1", language = "tr", displayName = "Commentary")

    @Test fun removedTranslationSelectionMigratesToCommentary() {
        assertEquals(commentary, selectTafsirEdition(listOf(commentary), "tr.translation"))
    }

    @Test fun existingSelectionIsPreserved() {
        val other = commentary.copy(identifier = "qp.2")
        assertEquals(other, selectTafsirEdition(listOf(commentary, other), other.identifier))
    }

    @Test fun emptyCatalogueHasNoInventedCommentary() {
        assertNull(selectTafsirEdition(emptyList(), "tr.translation"))
    }
}
