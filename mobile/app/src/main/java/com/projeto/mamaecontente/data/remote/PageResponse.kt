package com.projeto.mamaecontente.data.remote

import kotlin.math.ceil

data class PageMetadata(
    val size: Int = 0,
    val number: Int = 0,
    val totalElements: Long = 0L,
    val totalPages: Int = 0
)

data class PageResponse<T>(
    val content: List<T> = emptyList(),
    val page: PageMetadata? = null
)

fun <T> List<T>.toPageResponse(page: Int, size: Int): PageResponse<T> {
    val safeSize = if (size > 0) size else 20
    val safePage = if (page >= 0) page else 0
    val totalElements = this.size.toLong()
    val totalPages = if (this.isEmpty()) 0 else ceil(this.size.toDouble() / safeSize).toInt()
    val fromIndexLong = safePage.toLong() * safeSize.toLong()
    val slice = if (fromIndexLong >= this.size.toLong()) {
        emptyList()
    } else {
        val fromIndex = fromIndexLong.toInt()
        val toIndex = minOf(fromIndexLong + safeSize.toLong(), this.size.toLong()).toInt()
        this.subList(fromIndex, toIndex)
    }
    return PageResponse(
        content = slice,
        page = PageMetadata(
            size = safeSize,
            number = safePage,
            totalElements = totalElements,
            totalPages = totalPages
        )
    )
}

suspend fun <T> fetchAllPages(
    pageSize: Int = 50,
    maxPages: Int = 20,
    fetch: suspend (page: Int, size: Int) -> PageResponse<T>
): List<T> {
    val accumulated = mutableListOf<T>()
    var currentPage = 0
    while (currentPage < maxPages) {
        val response = fetch(currentPage, pageSize)
        accumulated.addAll(response.content)
        val totalPages = response.page?.totalPages
        val reachedEnd = when {
            totalPages != null -> totalPages == 0 || currentPage + 1 >= totalPages
            else -> response.content.isEmpty() || response.content.size < pageSize
        }
        if (reachedEnd) break
        currentPage++
    }
    return accumulated
}
