package com.skintrades.domain.search.builders

import com.skintrades.data.remote.dto.FilterOptionsDto
import com.skintrades.data.remote.dto.OptionDto
import com.skintrades.domain.search.*

class MarketplaceSearchSpecBuilder : SearchSpecBuilder {
    override fun build(filterOptions: FilterOptionsDto): SearchSpecResult {
        val filters = mutableListOf<FilterDefinition>()
        
        // 1. Search (Implicit)
        filters.add(
            FilterDefinition(
                key = "search",
                label = "Search",
                type = FilterType.TEXT
            )
        )

        // 2. Category Type (Skins, Crates, etc.)
        val categoryOptions = listOf(
            FilterOption("skins", "Skins", "skins"),
            FilterOption("crates", "Crates", "crates"),
            FilterOption("stickers", "Stickers", "stickers"),
            FilterOption("agents", "Agents", "agents")
        )
        filters.add(
            FilterDefinition(
                key = "type",
                label = "Category",
                type = FilterType.SELECT,
                options = categoryOptions
            )
        )

        // 3. Skins Filters
        filterOptions.skins?.let { skins ->
            // Weapons
            skins.weapons?.let { weapons ->
                filters.add(
                    FilterDefinition(
                        key = "weapon",
                        label = "Weapon",
                        type = FilterType.SELECT,
                        options = weapons.mapNotNull { it.toFilterOption() },
                        dependencies = listOf(FilterDependency("type", "skins"))
                    )
                )
            }
            // Rarities (Skins)
            skins.rarities?.let { rarities ->
                filters.add(
                    FilterDefinition(
                        key = "rarity",
                        label = "Rarity",
                        type = FilterType.SELECT,
                        options = rarities.mapNotNull { it.toFilterOption() },
                        dependencies = listOf(FilterDependency("type", "skins"))
                    )
                )
            }
        }

        // 4. Crates Filters
        filterOptions.crates?.let { crates ->
             // Types (Crates) - mapped to 'crate_type' to avoid collision if needed, or just 'sub_type'
             crates.types?.let { types ->
                filters.add(
                    FilterDefinition(
                        key = "crate_type",
                        label = "Crate Type",
                        type = FilterType.SELECT,
                        options = types.mapNotNull { it.toFilterOption() },
                        dependencies = listOf(FilterDependency("type", "crates"))
                    )
                )
            }
             crates.rarities?.let { rarities ->
                filters.add(
                    FilterDefinition(
                        key = "rarity", // Reusing key 'rarity' but dependent on crates
                        label = "Rarity",
                        type = FilterType.SELECT,
                        options = rarities.mapNotNull { it.toFilterOption() },
                        dependencies = listOf(FilterDependency("type", "crates"))
                    )
                )
            }
        }
        
        // 5. Stickers Filters
        filterOptions.stickers?.let { stickers ->
             stickers.types?.let { types ->
                filters.add(
                    FilterDefinition(
                        key = "sticker_type",
                        label = "Sticker Type",
                        type = FilterType.SELECT,
                        options = types.mapNotNull { it.toFilterOption() },
                        dependencies = listOf(FilterDependency("type", "stickers"))
                    )
                )
            }
             stickers.rarities?.let { rarities ->
                filters.add(
                    FilterDefinition(
                        key = "rarity",
                        label = "Rarity",
                        type = FilterType.SELECT,
                        options = rarities.mapNotNull { it.toFilterOption() },
                        dependencies = listOf(FilterDependency("type", "stickers"))
                    )
                )
            }
            stickers.effects?.let { effects ->
                 filters.add(
                    FilterDefinition(
                        key = "effect",
                        label = "Effect",
                        type = FilterType.SELECT,
                        options = effects.mapNotNull { it.toFilterOption() },
                        dependencies = listOf(FilterDependency("type", "stickers"))
                    )
                )
            }
        }

        // 6. Agents Filters
        filterOptions.agents?.let { agents ->
             agents.teams?.let { teams ->
                filters.add(
                    FilterDefinition(
                        key = "team",
                        label = "Team",
                        type = FilterType.SELECT,
                        options = teams.mapNotNull { it.toFilterOption() },
                        dependencies = listOf(FilterDependency("type", "agents"))
                    )
                )
            }
             agents.rarities?.let { rarities ->
                filters.add(
                    FilterDefinition(
                        key = "rarity",
                        label = "Rarity",
                        type = FilterType.SELECT,
                        options = rarities.mapNotNull { it.toFilterOption() },
                        dependencies = listOf(FilterDependency("type", "agents"))
                    )
                )
            }
        }

        val initialSpec = InitialSpec(
            spec = mapOf(
                "type" to null, // Default category
                "page" to 0,
                "size" to 20
            )
        )

        val queryParamMapping = QueryParamMapping { spec ->
            val params = mutableMapOf<String, String>()
            spec.forEach { (key, value) ->
                value?.let { params[key] = it.toString() }
            }
            params
        }

        return SearchSpecResult(
            normalizedSchema = NormalizedSchema(filters),
            initialSpec = initialSpec,
            queryParamMapping = queryParamMapping
        )
    }

    private fun OptionDto.toFilterOption(): FilterOption? {
        if (this.id == null || this.name == null) return null
        return FilterOption(id = this.id, name = this.name, value = this.id)
    }
}
