/*
 * *
 *  * Created by sofamaniac
 *  * Copyright (c) 2026 . All rights reserved.
 *  * Last modified 1/12/26, 10:10 PM
 *
 */

package com.sofamaniac.crabir.ui.postFeed

import android.util.Log
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import com.sofamaniac.crabir.data.local.dao.VisitedPostsDao
import com.sofamaniac.crabir.data.local.entities.CommunityViewEntity
import com.sofamaniac.crabir.data.remote.dto.Timeframe
import com.sofamaniac.crabir.data.remote.dto.post.Sort
import com.sofamaniac.crabir.domain.model.CommunityData
import com.sofamaniac.crabir.domain.model.Fullname
import com.sofamaniac.crabir.domain.model.RedditAccount
import com.sofamaniac.crabir.domain.model.votable.VotableData
import com.sofamaniac.crabir.domain.model.votable.post.DUMMY_POST
import com.sofamaniac.crabir.domain.model.votable.post.PostData
import com.sofamaniac.crabir.domain.repository.CommunityCache
import com.sofamaniac.crabir.domain.repository.feed.FeedParams
import com.sofamaniac.crabir.domain.repository.feed.FeedSource
import com.sofamaniac.crabir.domain.repository.feed.PostFeedRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

interface FeedViewModelInterface<T : VotableData> {
    val filters: StateFlow<(T) -> Boolean>
    fun updateFilters(filters: (T) -> Boolean)
    val listState: LazyStaggeredGridState
    val data: Flow<PagingData<T>>
    var needScrollToTop: Boolean

    fun refresh()

    fun isPostRead(post: PostData): Boolean

    fun setAccount(account: RedditAccount)
}

object FeedViewModelInterfacePreview : FeedViewModelInterface<PostData> {
    private var _filters = MutableStateFlow<(PostData) -> Boolean>({ true })
    override val filters: StateFlow<(PostData) -> Boolean> = _filters.asStateFlow()
    override fun updateFilters(filters: (PostData) -> Boolean) {
        this._filters.value = filters
    }

    override val listState: LazyStaggeredGridState = LazyStaggeredGridState()
    override val data: Flow<PagingData<PostData>> =
        flowOf(
            PagingData.from(
                List(100) {
                    DUMMY_POST.copy(
                        id = it.toString(),
                        name = Fullname(it.toString())
                    )
                }
            )
        )
    override var needScrollToTop: Boolean = false

    override fun refresh() = Unit

    override fun isPostRead(post: PostData): Boolean {
        return false
    }

    override fun setAccount(account: RedditAccount) = Unit
}

abstract class PostFeedViewModel<T : CommunityData>(
    private val repository: PostFeedRepository<FeedParams>,
    visitedPostsDao: VisitedPostsDao,
    private val communityRepository: CommunityCache<T>,
    initialSort: Sort,
    initialTimeframe: Timeframe?,
    private var account: RedditAccount,
) : ViewModel(), FeedViewModelInterface<PostData> {

    override val listState = LazyStaggeredGridState()
    override var needScrollToTop = false
    private val _params = MutableStateFlow(
        FeedParams(
            sort = initialSort,
            timeframe = initialTimeframe,
        )
    )

    val params: StateFlow<FeedParams> = _params.asStateFlow()

    private var _filters = MutableStateFlow<(PostData) -> Boolean>({ true })
    override val filters: StateFlow<(PostData) -> Boolean> = _filters.asStateFlow()
    override fun updateFilters(filters: (PostData) -> Boolean) {
        _filters.value = filters
    }

    val history = visitedPostsDao.getHistoryFlow()
        .stateIn(viewModelScope, started = SharingStarted.Eagerly, initialValue = emptyList())

    override fun refresh() {
        needScrollToTop = true
        feedSource?.invalidate()
        repository.refresh()
    }

    override fun setAccount(account: RedditAccount) {
        if (this.account == account) return
        this.account = account
        refresh()
    }

    private var feedSource: FeedSource<FeedParams, PostData>? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    override val data: Flow<PagingData<PostData>> = Pager(
        config = PagingConfig(pageSize = 100, prefetchDistance = 10, initialLoadSize = 100),
        initialKey = Fullname(""),
        pagingSourceFactory = {
            FeedSource(
                repository,
                params.value,
            ).also { feedSource = it }
        }
    )
        .flow.cachedIn(
            viewModelScope
        ).flatMapLatest { pagingData ->
            filters.map { filters -> pagingData.filter(filters) }
        }

    open suspend fun createViewEntity(name: String): CommunityViewEntity =
        withContext(Dispatchers.IO) {
            val info = communityRepository.getBySlug(name)
            if (info == null) {
                Log.e("PostFeedViewModel", "Failed to find $name in community repository")
                CommunityViewEntity(name, displayName = "")
            } else {
                CommunityViewEntity(name, displayName = info.displayNamePrefixed)
            }
        }

    fun updateData(data: T?) {
        Log.d("PostFeedViewModel", "updateData: $data")
        if (data == null) return
        viewModelScope.launch(Dispatchers.IO) {
            communityRepository.update(data)
        }
    }

    fun updateSort(sort: Sort, timeframe: Timeframe? = null) {
        val needRefresh = params.value.sort != sort || params.value.timeframe != timeframe
        Log.d("PostFeedViewModel", "_params: ${params.value}, sort: $sort, timeframe: $timeframe")
        _params.update {
            if (!needRefresh) {
                it
            } else {
                it.copy(sort = sort, timeframe = timeframe)
            }
        }
        if (needRefresh) {
            Log.d("PostFeedViewModel", "updateSort: Updating sort to $sort")
            refresh()
        }
    }

    override fun isPostRead(post: PostData): Boolean {
        return history.value.contains(post.name)
    }
}
