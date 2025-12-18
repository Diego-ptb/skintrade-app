package com.skintrades.data.remote.dto

data class SortObject(
    val direction: String?,
    val nullHandling: String?,
    val ascending: Boolean?,
    val property: String?,
    val ignoreCase: Boolean?
)

