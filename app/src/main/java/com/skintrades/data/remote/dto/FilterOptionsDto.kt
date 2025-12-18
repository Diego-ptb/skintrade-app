package com.skintrades.data.remote.dto

data class FilterOptionsDto(
    val skins: SkinFilters?,
    val crates: CrateFilters?,
    val soundtracks: Any?,
    val stickers: StickerFilters?,
    val agents: AgentFilters?
)

