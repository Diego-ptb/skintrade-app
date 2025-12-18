package com.skintrades.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.skintrades.domain.search.FilterDefinition
import com.skintrades.domain.search.FilterType
import com.skintrades.ui.i18n.AppStrings

@Composable
fun FilterSheetContent(
    filterSchema: List<FilterDefinition>,
    currentSpec: Map<String, Any?>,
    strings: AppStrings,
    onApply: (Map<String, Any?>) -> Unit,
    onClear: () -> Unit,
    onUpdateField: (String, Any?) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = strings.filterCategoryHeader,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        // Category (Type) Filter
        val typeFilter = filterSchema.find { it.key == "type" }
        if (typeFilter != null) {
            Text(strings.filterCategoryLabel, style = MaterialTheme.typography.titleMedium)
            FilterDropdown(
                label = strings.filterCategoryLabel,
                options = typeFilter.options,
                selectedOptionId = currentSpec[typeFilter.key] as? String,
                onOptionSelected = { onUpdateField(typeFilter.key, it) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Dynamic Filters
        val otherFilters = filterSchema.filter {
            it.type == FilterType.SELECT && it.key != "type"
        }
        
        for (filter in otherFilters) {
            // Check dependencies
            val isVisible = filter.dependencies.all { dep ->
                currentSpec[dep.key]?.toString() == dep.value
            }

            if (isVisible) {
                Text(filter.label, style = MaterialTheme.typography.titleMedium)
                FilterDropdown(
                    label = filter.label,
                    options = filter.options,
                    selectedOptionId = currentSpec[filter.key] as? String,
                    onOptionSelected = { onUpdateField(filter.key, it) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onClear,
                modifier = Modifier.weight(1f)
            ) {
                Text(strings.cancelButton)
            }
            Button(
                onClick = { onApply(currentSpec) },
                modifier = Modifier.weight(1f)
            ) {
                Text(strings.applyFilters)
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}


