package com.sofamaniac.crabir.domain.repository

import com.skydoves.retrofit.adapters.result.onSuccessSuspend
import com.sofamaniac.crabir.data.remote.reddit.MultiAPI
import com.sofamaniac.crabir.data.remote.reddit.MultiRequestBodyModel
import com.sofamaniac.crabir.domain.repository.feed.MultiCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.core.annotation.Singleton

@Singleton
class MultiRepository(val reddit: MultiAPI, val multiCache: MultiCache) {

    private suspend fun updateMulti(multi: String): Result<Unit> {
        val info = reddit.getMultiInfo(multi).onSuccessSuspend { info ->
            multiCache.update(info.data)
        }
        return info.map {}
    }

    /** Add a subreddit to a multi
     * @param multi The path of the multi to add the subreddit to
     * @param subreddit The display name of the subreddit to add
     */
    suspend fun addSubreddit(multi: String, subreddit: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val body = MultiRequestBodyModel.AddSubreddit(subreddit)
            reddit
                .addSubredditToMulti(multi, subreddit, body.toJson())
                .then { updateMulti(multi) }
        }

    /** Remove a subreddit from a multi
     * @param multi The path of the multi to remove the subreddit from
     * @param subreddit The display name of the subreddit to remove
     */
    suspend fun removeSubreddit(multi: String, subreddit: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            reddit
                .removeSubredditFromMulti(multi, subreddit)
                .then { updateMulti(multi) }
        }
}
