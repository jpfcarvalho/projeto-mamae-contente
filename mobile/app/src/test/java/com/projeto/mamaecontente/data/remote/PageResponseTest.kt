package com.projeto.mamaecontente.data.remote

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class PageResponseTest {

    @Test
    fun `toPageResponse fatia corretamente paginas e metadados VIA_DTO`() {
        val items = (1..25).toList()

        val page0 = items.toPageResponse(page = 0, size = 10)
        assertEquals(10, page0.content.size)
        assertEquals(0, page0.page?.number)
        assertEquals(3, page0.page?.totalPages)
        assertEquals(25L, page0.page?.totalElements)

        val page2 = items.toPageResponse(page = 2, size = 10)
        assertEquals(listOf(21, 22, 23, 24, 25), page2.content)
        assertEquals(2, page2.page?.number)
    }

    @Test
    fun `Gson desserializa JSON real do Spring Boot VIA_DTO corretamente`() {
        val json = """
            {
              "content": ["A", "B"],
              "page": {
                "size": 20,
                "number": 0,
                "totalElements": 40,
                "totalPages": 2
              }
            }
        """.trimIndent()
        val type = object : TypeToken<PageResponse<String>>() {}.type
        val parsed: PageResponse<String> = Gson().fromJson(json, type)

        assertEquals(listOf("A", "B"), parsed.content)
        assertNotNull(parsed.page)
        assertEquals(20, parsed.page?.size)
        assertEquals(0, parsed.page?.number)
        assertEquals(40L, parsed.page?.totalElements)
        assertEquals(2, parsed.page?.totalPages)
    }

    @Test
    fun `fetchAllPages acumula todas as paginas sem chamada extra vazia`() = runTest {
        val exactMultiple = (1..40).toList()
        var callsExact = 0
        val resultExact = fetchAllPages(pageSize = 20) { page, size ->
            callsExact++
            exactMultiple.toPageResponse(page, size)
        }
        assertEquals(40, resultExact.size)
        assertEquals(2, callsExact)

        val nonMultiple = (1..55).toList()
        var callsNonMultiple = 0
        val resultNonMultiple = fetchAllPages(pageSize = 20) { page, size ->
            callsNonMultiple++
            nonMultiple.toPageResponse(page, size)
        }
        assertEquals(55, resultNonMultiple.size)
        assertEquals(3, callsNonMultiple)
    }

    @Test
    fun `fetchAllPages respeita limite de seguranca maxPages`() = runTest {
        val allItems = (1..100).toList()
        var calls = 0

        val result = fetchAllPages(pageSize = 10, maxPages = 3) { page, size ->
            calls++
            allItems.toPageResponse(page, size)
        }

        assertEquals(30, result.size)
        assertEquals(3, calls)
    }
}
