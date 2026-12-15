package org.ferdidrgn.hudaquran.data.remote

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class FawazQuranApiTest {
    @Test
    fun catalogRetainsAttributionAndDropsRomanizations() {
        val catalog = """{
            "tur_elmalili": {"name":"tur-elmalili","author":"Elmalili Hamdi Yazir","language":"Turkish","source":"Tanzil","direction":"ltr"},
            "tur_elmalili_la": {"name":"tur-elmalili-la","author":"Elmalili Hamdi Yazir","language":"Turkish","source":"Tanzil","direction":"ltr"},
            "urd_writer": {"name":"urd-writer","author":"Writer","language":"Urdu","source":"Publisher","direction":"rtl"}
        }"""
        val editions = parseFawazEditionCatalog(catalog)
        assertEquals(listOf("tur-elmalili", "urd-writer"), editions.map { it.id })
        assertEquals("Tanzil", editions.first().originalSource)
        assertEquals("rtl", editions.last().direction)
    }

    @Test
    fun chapterRejectsMissingOrReorderedVerses() {
        val good = """{"chapter":[
            {"chapter":1,"verse":1,"text":"first"},
            {"chapter":1,"verse":2,"text":"second"}
        ]}"""
        assertEquals(mapOf(1 to "first", 2 to "second"), parseFawazChapter(good, 1, 2))
        assertFailsWith<IllegalStateException> { parseFawazChapter(good, 1, 3) }
        assertFailsWith<IllegalStateException> {
            parseFawazChapter(good.replace("\"verse\":2", "\"verse\":1"), 1, 2)
        }
    }
}
