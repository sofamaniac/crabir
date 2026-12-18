package com.sofamaniac.crabir.domain.repository

import com.sofamaniac.crabir.data.remote.reddit.MultiAPI
import com.sofamaniac.crabir.data.remote.reddit.MultiRequestBodyModel

class MultiRepository(val reddit: MultiAPI) {
    /** Add a subreddit to a multi
     * @param multi The path of the multi to add the subreddit to
     * @param subreddit The display name of the subreddit to add
     */
    suspend fun addSubreddit(multi: String, subreddit: String): Result<Unit> {
        // TODO update multi on success
        val body =
            MultiRequestBodyModel.AddSubreddit(subreddit)
        return reddit.addSubredditToMulti(multi, subreddit, body.toJson())
    }

    /** Remove a subreddit from a multi
     * @param multi The path of the multi to remove the subreddit from
     * @param subreddit The display name of the subreddit to remove
     */
    suspend fun removeSubreddit(multi: String, subreddit: String): Result<Unit> {
        // TODO update multi on success
        return reddit.removeSubredditFromMulti(multi, subreddit)
    }
}
