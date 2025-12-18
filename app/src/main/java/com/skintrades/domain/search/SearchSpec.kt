package com.skintrades.domain.search

import com.skintrades.data.remote.dto.FilterOptionsDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SearchSpec(
    private val domainType: SearchDomain,
    private val builder: SearchSpecBuilder,
    private val onData: (NormalizedSchema) -> Unit,
    private val onSpecChange: (Map<String, Any?>) -> Unit,
    private val onQueryChange: (Map<String, String>) -> Unit
) {

    private val _currentSpec = MutableStateFlow<Map<String, Any?>>(emptyMap())
    val currentSpec: StateFlow<Map<String, Any?>> = _currentSpec.asStateFlow()

    private val _queryParams = MutableStateFlow<Map<String, String>>(emptyMap())
    val queryParams: StateFlow<Map<String, String>> = _queryParams.asStateFlow()

    private var queryParamMapping: QueryParamMapping? = null
    private var schema: NormalizedSchema? = null

    fun initialize(filterOptions: FilterOptionsDto) {
        val result = builder.build(filterOptions)
        this.schema = result.normalizedSchema
        this.queryParamMapping = result.queryParamMapping
        
        // Initialize spec
        updateSpec(result.initialSpec.spec)
        
        // Notify data
        onData(result.normalizedSchema)
    }

    fun updateField(key: String, value: Any?) {
        val newSpec = _currentSpec.value.toMutableMap()
        
        if (value == null) {
            newSpec.remove(key)
        } else {
            newSpec[key] = value
        }

        // Validate dependencies
        validateDependencies(key, value, newSpec)

        updateSpec(newSpec)
    }

    fun reset() {
        // In a real scenario, we might want to re-run the builder or store the initial spec
        // For now, let's just clear everything except maybe 'type' if we want to persist it,
        // but re-initializing or having a 'reset' method in builder might be better.
        // Simplified: just clear non-essential fields or revert to initial state if stored.
        // Assuming we want to keep the current 'type' at least.
        val currentType = _currentSpec.value["type"]
        val newSpec = mutableMapOf<String, Any?>()
        if (currentType != null) {
            newSpec["type"] = currentType
        }
        // Reset pagination
        newSpec["page"] = 0
        newSpec["size"] = 20
        
        updateSpec(newSpec)
    }

    fun setCategory(type: String) {
        val newSpec = mutableMapOf<String, Any?>()
        newSpec["type"] = type
        newSpec["page"] = 0
        newSpec["size"] = 20
        // Other fields are implicitly cleared by creating a new map
        updateSpec(newSpec)
    }

    private fun validateDependencies(changedKey: String, changedValue: Any?, spec: MutableMap<String, Any?>) {
        // If 'type' changes, we might need to clear fields that depend on the old type
        // But since we have a generic schema, we can check dependencies defined in the schema
        
        schema?.filters?.forEach { filter ->
            // If this filter depends on the changed key
            val dependency = filter.dependencies.find { it.key == changedKey }
            if (dependency != null) {
                // Check if the new value matches the dependency requirement
                if (changedValue.toString() != dependency.value) {
                    // If not, clear this filter's value
                    spec.remove(filter.key)
                }
            }
        }
    }

    private fun updateSpec(newSpec: Map<String, Any?>) {
        _currentSpec.value = newSpec
        onSpecChange(newSpec)

        queryParamMapping?.let { mapping ->
            val params = mapping.mapping(newSpec)
            _queryParams.value = params
            onQueryChange(params)
        }
    }
    
    fun getSpec(): Map<String, Any?> = _currentSpec.value
    fun getQueryParams(): Map<String, String> = _queryParams.value

    fun getAllFields(): Map<String, Any> {
        val fields = mutableMapOf<String, Any>()
        _currentSpec.value.forEach { (key, value) -> 
            if (value != null) fields[key] = value 
        }
        return fields
    }

    fun clear() {
        val newSpec = mutableMapOf<String, Any?>()
        // Keep type if present, or reset to default
        _currentSpec.value["type"]?.let { newSpec["type"] = it }
        updateSpec(newSpec)
    }
}
