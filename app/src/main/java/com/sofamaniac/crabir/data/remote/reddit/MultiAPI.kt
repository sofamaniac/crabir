package com.sofamaniac.crabir.data.remote.reddit

import com.sofamaniac.crabir.data.remote.dto.Thing
import com.sofamaniac.crabir.data.remote.dto.Thing.Listing
import com.sofamaniac.crabir.data.remote.dto.Thing.Post
import com.sofamaniac.crabir.domain.model.Fullname
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import com.sofamaniac.crabir.data.remote.dto.Timeframe as PostTimeframe
import com.sofamaniac.crabir.data.remote.dto.post.Sort as PostSort

interface MultiAPI {

    /** Get the list of multis the user is subscribed to. */
    @GET("/api/multi/mine.json?raw_json=1")
    suspend fun getMultireddits(
        @Query("expand_srs") expandSrs: Boolean = true,
    ): Result<List<Thing.Multi>>

    @GET("/api/multi/{path}")
    suspend fun getMultiInfo(@Path("path", encoded = true) path: String): Result<Thing.Multi>

    /** Get the post of a given multi.
     *
     * @param path The permalink of the multi
     * */
    @GET("{path}/{sort}.json")
    suspend fun getMultireddit(
        @Path("path", encoded = true) path: String,
        @Path("sort") sort: PostSort = PostSort.Best,
        @Query("after") after: Fullname? = null,
        @Query("before") before: String? = null,
        @Query("count") count: Int = 0,
        @Query("limit") limit: Int = API_LIMIT,
        @Query("t") timeframe: PostTimeframe? = null,
        @Query("sr_detail") srDetail: Boolean = true,
    ): Result<Listing<Post>>

    /** Add a subreddit to a multi
     * @param path The permalink of the multi
     * @param body The map {"model": {"name": subreddit name}}
     * @param subreddit The display name of the subreddit
     */
    @PUT("api/multi/{path}/r/{subreddit}")
    @FormUrlEncoded
    suspend fun addSubredditToMulti(
        @Path("path", encoded = true) path: String,
        @Path("subreddit", encoded = true) subreddit: String,
        @Field("model") model: String,
    ): Result<Unit>

    /** Remove a subreddit from a multi
     * @param path The permalink of the multi
     * @param subreddit The display name of the subreddit
     */
    @PUT("api/multi/{path}/r/{subreddit}")
    suspend fun removeSubredditFromMulti(
        @Path("path", encoded = true) path: String,
        @Path("subreddit", encoded = true) subreddit: String,
    ): Result<Unit>
}

@Serializable
sealed class MultiRequestBodyModel {

    fun toJson(): String {
        return Json.encodeToString(this)
    }

    @Serializable
    data class AddSubreddit(
        val name: String,
    ) : MultiRequestBodyModel()
}
