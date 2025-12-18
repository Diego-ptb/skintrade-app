package com.skintrades.domain.search

import com.skintrades.data.remote.dto.OptionDto

enum class SearchDomain(val value: String) {
    MARKETPLACE("marketplace"),
    INVENTORY("inventory"),
    CATALOG("catalog")
}

data class FilterDefinition(
    val key: String,
    val label: String,
    val type: FilterType,
    val options: List<FilterOption> = emptyList(),
    val dependencies: List<FilterDependency> = emptyList()
)

enum class FilterType {
    SELECT,
    TEXT,
    TOGGLE
}

data class FilterOption(
    val id: String?,
    val name: String?,
    val value: String
)

data class FilterDependency(
    val key: String,
    val value: String
)

data class NormalizedSchema(
    val filters: List<FilterDefinition>
)

data class InitialSpec(
    val spec: Map<String, Any?>
)

data class QueryParamMapping(
    val mapping: (Map<String, Any?>) -> Map<String, String>
)
