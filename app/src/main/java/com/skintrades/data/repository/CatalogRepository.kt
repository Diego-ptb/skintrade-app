package com.skintrades.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.skintrades.data.remote.ApiClient
import com.skintrades.data.remote.dto.CatalogItemSummaryDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class CatalogRepository {
    fun catalogStream(params: Map<String, String>): Flow<PagingData<CatalogItemSummaryDto>> {
        return Pager(
            config = PagingConfig(pageSize = params["size"]?.toIntOrNull() ?: DEFAULT_PAGE_SIZE, enablePlaceholders = false)
        ) {
            CatalogPagingSource(params)
        }.flow
    }

    private class CatalogPagingSource(
        private val params: Map<String, String>
    ) : PagingSource<Int, CatalogItemSummaryDto>() {
        override fun getRefreshKey(state: PagingState<Int, CatalogItemSummaryDto>): Int? {
            return state.anchorPosition?.let { anchor ->
                state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                    ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
            }
        }

        override suspend fun load(loadParams: LoadParams<Int>): LoadResult<Int, CatalogItemSummaryDto> {
            val page = loadParams.key ?: 0
            return try {
                val service = ApiClient.createCatalogService()
                val response = withContext(Dispatchers.IO) {
                    service.getItemsByCategory(
                        category = params["type"] ?: DEFAULT_CATEGORY,
                        search = params["search"],
                        weapon = params["weapon"],
                        rarity = params["rarity"],
                        type = params["crate_type"] ?: params["sticker_type"],
                        effect = params["effect"],
                        team = params["team"],
                        page = page,
                        size = loadParams.loadSize
                    ).execute()
                }
                if (!response.isSuccessful || response.body() == null) {
                    return LoadResult.Error(Exception("Catalog fetch failed: ${response.code()}"))
                }
                val body = response.body()!!
                LoadResult.Page(
                    data = body.content,
                    prevKey = if (page == 0) null else page - 1,
                    nextKey = if (body.last) null else page + 1
                )
            } catch (e: Exception) {
                LoadResult.Error(e)
            }
        }
    }

    companion object {
        private const val DEFAULT_PAGE_SIZE = 20
        private const val DEFAULT_CATEGORY = "skins"
    }
}
