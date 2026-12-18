package com.sofamaniac.crabir.data.remote.reddit

import com.sofamaniac.crabir.data.remote.dto.Thing
import retrofit2.http.GET
import retrofit2.http.Path

interface WikiAPI {
    @GET("{subreddit}/wiki/pages.json")
    suspend fun getWikiPages(
        @Path(
            "subreddit",
            encoded = true
        ) subreddit: String,
    ): Result<Thing.WikiPagesListing>

    @GET("{subreddit}/wiki/{page}.json")
    suspend fun getWikiPage(
        @Path(
            "subreddit",
            encoded = true
        ) subreddit: String,
        @Path(
            "page",
            encoded = true
        ) page: String,
    ): Result<Thing.WikiPage>
}
