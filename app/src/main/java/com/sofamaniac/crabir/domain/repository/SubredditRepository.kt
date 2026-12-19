package com.sofamaniac.crabir.domain.repository

import android.util.Log
import com.sofamaniac.crabir.data.remote.dto.Thing
import com.sofamaniac.crabir.data.remote.dto.subreddit.SubredditDTOMapper
import com.sofamaniac.crabir.data.remote.reddit.RedditAPIService
import com.sofamaniac.crabir.data.remote.reddit.SubscribeAction
import com.sofamaniac.crabir.domain.model.SubredditData
import com.sofamaniac.crabir.domain.repository.feed.SubredditCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import org.koin.core.annotation.ViewModelScope

@ViewModelScope
class SubredditRepository(
    val reddit: RedditAPIService,
    val subredditCache: SubredditCache,
    val multiRepository: MultiRepository,
) {

    val info: MutableStateFlow<SubredditData?> = MutableStateFlow(null)
    val moderators: MutableStateFlow<Thing.UserListing?> = MutableStateFlow(null)
    suspend fun initialize(subreddit: String) = withContext(Dispatchers.IO) {
        info.value = subredditCache.getBySlug(subreddit)
        if (info.value == null) {
            reddit.getSubInfo(subreddit).onFailure {
                Log.e("SubredditRepository", "initialize: failed to get subreddit info", it)
            }.map { res -> SubredditDTOMapper.map(res.data) }
                .getOrNull().also { info.value = it }
        }
        if (info.value != null) {
            subredditCache.update(info.value!!)
        }
    }

    suspend fun favorite(target: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        val infoLoc = info.value ?: return@withContext Result.success(Unit)
        reddit.favorite(info.value!!.displayName, target).onSuccess {
            info.value = infoLoc.copy(userHasFavorited = target)
            info.value?.let { subredditCache.update(it) }
        }
    }

    suspend fun subscribe(action: SubscribeAction): Result<Unit> = withContext(Dispatchers.IO) {
        val infoLoc = info.value ?: return@withContext Result.success(Unit)
        reddit.subscribe(action, info.value!!.displayName).onSuccess {
            info.value =
                infoLoc.copy(userIsSubscriber = action == SubscribeAction.SUBSCRIBE)
            info.value?.let { subredditCache.update(it) }
        }
    }

    suspend fun addToMulti(multi: String): Result<Unit> = withContext(Dispatchers.IO) {
        val infoLoc = info.value ?: return@withContext Result.success(Unit)
        multiRepository.addSubreddit(multi, infoLoc.displayName)
    }

    suspend fun getModerators(): Result<Thing.UserListing> = withContext(Dispatchers.IO) {
        if (moderators.value != null) {
            return@withContext Result.success(moderators.value!!)
        }
        val infoLoc = info.value ?: return@withContext Result.failure(Exception("No info"))
        reddit.getModerators(infoLoc.displayNamePrefixed).onSuccess {
            moderators.value = it
        }
    }

    suspend fun getWikiPage(page: String): Result<Thing.WikiPage> = withContext(Dispatchers.IO) {
        val infoLoc = info.value ?: return@withContext Result.failure(Exception("No info"))
        reddit.getWikiPage(infoLoc.displayNamePrefixed, page)
    }

    suspend fun getWikiPages(): Result<List<String>> = withContext(Dispatchers.IO) {
        val infoLoc = info.value ?: return@withContext Result.failure(Exception("No info"))
        reddit.getWikiPages(infoLoc.displayNamePrefixed).map { it.data }
    }
}
