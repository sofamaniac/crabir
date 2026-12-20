package com.sofamaniac.crabir.ui.postFeed.subreddit

import androidx.lifecycle.viewModelScope
import com.sofamaniac.crabir.data.local.dao.VisitedPostsDao
import com.sofamaniac.crabir.data.remote.dto.Timeframe
import com.sofamaniac.crabir.data.remote.dto.post.Sort
import com.sofamaniac.crabir.data.remote.reddit.SubscribeAction
import com.sofamaniac.crabir.domain.model.RedditAccount
import com.sofamaniac.crabir.domain.model.SubredditData
import com.sofamaniac.crabir.domain.repository.SubredditRepository
import com.sofamaniac.crabir.domain.repository.SubscriptionsRepository
import com.sofamaniac.crabir.domain.repository.feed.SubredditCache
import com.sofamaniac.crabir.domain.repository.feed.SubredditPostsRepository
import com.sofamaniac.crabir.ui.postFeed.PostFeedViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class SubredditViewModel(
    postRepository: SubredditPostsRepository,
    private val subRepository: SubredditRepository,
    subscriptions: SubscriptionsRepository,
    visitedPostsDao: VisitedPostsDao,
    cache: SubredditCache,
    /** Subreddit's prefixed display name */
    @InjectedParam slug: String,
    @InjectedParam initialSort: Sort,
    @InjectedParam initialTimeframe: Timeframe?,
    @InjectedParam account: RedditAccount,
) : PostFeedViewModel<SubredditData>(
    postRepository,
    visitedPostsDao,
    cache,
    initialSort,
    initialTimeframe,
    account,
), SubredditActions {

    val info = subRepository.info.asStateFlow()
    override val multis = subscriptions.multis
    override val moderators = subRepository.moderators

    private val _showBottomSheet: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val showBottomSheet: StateFlow<Boolean> = _showBottomSheet.asStateFlow()


    init {
        val slug = if (slug.contains("/")) slug else "r/$slug"
        postRepository.updateSubreddit(slug)
        viewModelScope.launch {
            subRepository.initialize(slug)
        }
    }

    override fun subscribe() {
        viewModelScope.launch {
            subRepository.subscribe(SubscribeAction.SUBSCRIBE)
        }
    }

    override fun unsubscribe() {
        viewModelScope.launch {
            subRepository.subscribe(SubscribeAction.UNSUBSCRIBE)
        }
    }

    override fun favorite(target: Boolean) {
        viewModelScope.launch {
            subRepository.favorite(target)
        }
    }

    override fun addToMulti(multi: String) {
        viewModelScope.launch {
            subRepository.addToMulti(multi)
        }
    }

    override fun createPost() {
        _showBottomSheet.value = true
    }

    override fun fetchModerators() {
        viewModelScope.launch {
            subRepository.getModerators()
        }
    }

    fun hideSheet() {
        _showBottomSheet.value = false
    }

}
