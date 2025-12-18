package com.skintrades.domain.search

import com.skintrades.data.remote.dto.FilterOptionsDto

interface SearchSpecBuilder {
    fun build(filterOptions: FilterOptionsDto): SearchSpecResult
}

data class SearchSpecResult(
    val normalizedSchema: NormalizedSchema,
    val initialSpec: InitialSpec,
    val queryParamMapping: QueryParamMapping
)
