package com.skintrades.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.skintrades.data.local.TokenManager
import com.skintrades.data.remote.ApiClient
import com.skintrades.data.remote.dto.ListingDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class MarketplaceRepository(private val tokenManager: TokenManager) {
    fun listingsStream(params: Map<String, String>, isMyListings: Boolean): Flow<PagingData<ListingDto>> {
        val token = tokenManager.getToken() ?: throw IllegalStateException("Missing auth token")
        return Pager(
            config = PagingConfig(pageSize = params["size"]?.toIntOrNull() ?: DEFAULT_PAGE_SIZE, enablePlaceholders = false)
        ) {
            MarketplacePagingSource(token, tokenManager.getUserId().orEmpty(), params, isMyListings)
        }.flow
    }

    private class MarketplacePagingSource(
        private val token: String,
        private val userId: String,
        private val params: Map<String, String>,
        private val isMyListings: Boolean
    ) : PagingSource<Int, ListingDto>() {
        override fun getRefreshKey(state: PagingState<Int, ListingDto>): Int? {
            return state.anchorPosition?.let { anchor ->
                state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                    ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
            }
        }

        override suspend fun load(loadParams: LoadParams<Int>): LoadResult<Int, ListingDto> {
            val page = loadParams.key ?: 0
            return try {
                val service = ApiClient.createMarketplaceService(token)
                val response = withContext(Dispatchers.IO) {
                    if (isMyListings) {
                        service.getUserListings(
                            userId = userId,
                            status = params["status"],
                            page = page,
                            size = loadParams.loadSize
                        ).execute()
                    } else {
                        service.getListings(
                            search = params["search"],
                            weapon = params["weapon"],
                            rarity = params["rarity"],
                            type = params["type"],
                            team = params["team"],
                            page = page,
                            size = loadParams.loadSize
                        ).execute()
                    }
                }
                if (!response.isSuccessful || response.body() == null) {
                    return LoadResult.Error(Exception("Marketplace fetch failed: ${response.code()}"))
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
