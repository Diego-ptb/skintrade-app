package com.skintrades.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.skintrades.data.local.TokenManager
import com.skintrades.data.remote.ApiClient
import com.skintrades.data.remote.dto.InventoryItemDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class InventoryRepository(private val tokenManager: TokenManager) {
    fun inventoryStream(params: Map<String, String>): Flow<PagingData<InventoryItemDto>> {
        val token = tokenManager.getToken() ?: throw IllegalStateException("Missing auth token")
        val userId = tokenManager.getUserId() ?: throw IllegalStateException("Missing user id")
        return Pager(
            config = PagingConfig(pageSize = params["size"]?.toIntOrNull() ?: DEFAULT_PAGE_SIZE, enablePlaceholders = false)
        ) {
            InventoryPagingSource(token, userId, params)
        }.flow
    }

    private class InventoryPagingSource(
        private val token: String,
        private val userId: String,
        private val params: Map<String, String>
    ) : PagingSource<Int, InventoryItemDto>() {
        override fun getRefreshKey(state: PagingState<Int, InventoryItemDto>): Int? {
            return state.anchorPosition?.let { anchor ->
                state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                    ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
            }
        }

        override suspend fun load(paramsLoad: LoadParams<Int>): LoadResult<Int, InventoryItemDto> {
            val page = paramsLoad.key ?: 0
            return try {
                val service = ApiClient.createInventoryService(token)
                val response = withContext(Dispatchers.IO) {
                    service.getUserInventory(
                        userId = userId,
                        search = params["search"],
                        weapon = params["weapon"],
                        rarity = params["rarity"],
                        type = params["type"],
                        status = params["status"],
                        page = page,
                        size = paramsLoad.loadSize
                    ).execute()
                }
                if (!response.isSuccessful || response.body() == null) {
                    return LoadResult.Error(Exception("Inventory fetch failed: ${response.code()}"))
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
    }
}
