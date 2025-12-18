package com.skintrades.data.remote.dto

data class PageableObject(
    val offset: Long,
    val sort: SortObject?,
    val paged: Boolean,
    val pageNumber: Int,
    val pageSize: Int,
    val unpaged: Boolean
)

