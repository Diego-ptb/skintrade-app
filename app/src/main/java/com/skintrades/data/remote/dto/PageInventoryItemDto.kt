package com.skintrades.data.remote.dto

data class PageInventoryItemDto(
    val content: List<InventoryItemDto>,
    val totalElements: Long,
    val totalPages: Int,
    val size: Int,
    val number: Int,
    val sort: SortObject?,
    val numberOfElements: Int,
    val pageable: PageableObject?,
    val last: Boolean,
    val first: Boolean,
    val empty: Boolean
)

