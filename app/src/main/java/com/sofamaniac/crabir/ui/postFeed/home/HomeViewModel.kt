package com.sofamaniac.crabir.ui.postFeed.home

import com.sofamaniac.crabir.data.local.dao.VisitedPostsDao
import com.sofamaniac.crabir.data.local.entities.CommunityViewEntity
import com.sofamaniac.crabir.data.remote.dto.Timeframe
import com.sofamaniac.crabir.data.remote.dto.post.Sort
import com.sofamaniac.crabir.domain.model.RedditAccount
import com.sofamaniac.crabir.domain.model.SubredditData
import com.sofamaniac.crabir.domain.repository.feed.HomeRepository
import com.sofamaniac.crabir.domain.repository.feed.SubredditCache
import com.sofamaniac.crabir.ui.postFeed.PostFeedViewModel
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class HomeViewModel(
    repository: HomeRepository,
    visitedPostsDao: VisitedPostsDao,
    cache: SubredditCache,
    @InjectedParam initialSort: Sort,
    @InjectedParam initialTimeframe: Timeframe?,
    @InjectedParam account: RedditAccount,
) : PostFeedViewModel<SubredditData>(
    repository,
    visitedPostsDao,
    cache,
    initialSort,
    initialTimeframe,
    account,
) {
    override suspend fun createViewEntity(name: String): CommunityViewEntity {
        return CommunityViewEntity(name = name, displayName = "Home")
    }
}
