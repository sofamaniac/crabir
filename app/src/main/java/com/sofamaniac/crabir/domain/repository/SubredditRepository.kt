package com.sofamaniac.crabir.domain.repository

import com.sofamaniac.crabir.data.remote.dto.subreddit.SubredditDTOMapper
import com.sofamaniac.crabir.data.remote.reddit.MultiRequestBodyModel
import com.sofamaniac.crabir.data.remote.reddit.RedditAPIService
import com.sofamaniac.crabir.data.remote.reddit.SubscribeAction
import com.sofamaniac.crabir.domain.model.SubredditData
import com.sofamaniac.crabir.domain.repository.feed.SubredditCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import org.koin.core.annotation.ViewModelScope

@ViewModelScope
class SubredditRepository(val reddit: RedditAPIService, val subredditCache: SubredditCache) {

    val info: MutableStateFlow<SubredditData?> = MutableStateFlow(null)
    suspend fun initialize(subreddit: String) = withContext(Dispatchers.IO) {
        info.value = subredditCache.getBySlug(subreddit)
        if (info.value == null) {
            reddit.getSubInfo(subreddit).map { res -> SubredditDTOMapper.map(res.data) }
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
        val body = MultiRequestBodyModel.AddSubreddit(infoLoc.displayName)
        reddit.addSubredditToMulti(
            multi.removePrefix("/").removeSuffix("/"),
            infoLoc.displayName,
            body.toJson()
        )
    }
}
