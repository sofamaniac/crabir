/*
 * *
 *  * Created by sofamaniac
 *  * Copyright (c) 2026 . All rights reserved.
 *  * Last modified 1/12/26, 11:40 PM
 *
 */

package com.sofamaniac.crabir.data.remote.dto

import com.sofamaniac.crabir.data.remote.dto.comment.CommentDTO
import com.sofamaniac.crabir.data.remote.dto.comment.CommentDataMapper
import com.sofamaniac.crabir.data.remote.dto.post.PostDTO
import com.sofamaniac.crabir.data.remote.dto.subreddit.SubredditDTO
import com.sofamaniac.crabir.data.remote.dto.subreddit.dummySubredditData
import com.sofamaniac.crabir.data.remote.dto.user.UserDTO
import com.sofamaniac.crabir.domain.model.Fullname
import com.sofamaniac.crabir.domain.model.votable.CommentType
import com.sofamaniac.crabir.domain.repository.DataInterface
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonClassDiscriminator
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalSerializationApi::class)
@Serializable
@JsonClassDiscriminator("kind")
sealed class Thing : DataInterface {

    @Serializable
    @SerialName("t1")
    data class Comment(val data: CommentDTO) : Thing() {
        override val id: String = data.id
        override val name: Fullname = data.name

        fun toCommentType(): CommentType.Comment {
            return CommentType.Comment(CommentDataMapper.map(data))
        }
    }

    @Serializable
    @SerialName("t2")
    data class User(val data: UserDTO) : Thing() {
        @OptIn(ExperimentalUuidApi::class)
        override val id: String
            get() = data.id.ifBlank { Uuid.random().toString() }
        override val name: Fullname = data.name
    }

    @Serializable
    @SerialName("t3")
    data class Post(val data: PostDTO) : Thing() {
        override val id: String = data.id
        override val name: Fullname = data.fullname
    }

    @Serializable
    @SerialName("t4")
    data class Message(val data: MessageDTO) : Thing() {
        override val id: String = data.id
        override val name: Fullname = data.name
    }

    @Serializable
    @SerialName("t5")
    data class Subreddit(val data: SubredditDTO = dummySubredditData()) :
        Thing() {
        override val id: String = data.id
        override val name: Fullname = data.name
    }


    @Serializable
    @SerialName("Listing")
    data class Listing<T>(
        val data: ListingData<T>,
    ) : Thing(), Iterable<T> {

        override val id: String = "Listing"
        override val name: Fullname = Fullname("Listing")

        val size: Int get() = data.children.size

        operator fun get(n: Int): T {
            return data.children[n]
        }

        override fun iterator(): Iterator<T> {
            return data.children.iterator()
        }

        fun isEmpty(): Boolean {
            return data.children.isEmpty()
        }
    }

    @Serializable
    @SerialName("UserList")
    data class UserListing(
        val data: ListingData<ModeratorInfo>,
    ) : Thing() {
        override val id: String = "UserList"
        override val name: Fullname = Fullname("UserList")
    }

    @Serializable
    @SerialName("wikipagelisting")
    data class WikiPagesListing(val data: List<String>) : Thing() {
        override val id: String = "wikipagelisting"
        override val name: Fullname = Fullname("wikipagelisting")
    }

    @Serializable
    @SerialName("wikipage")
    data class WikiPage(val data: WikiPageData) : Thing() {
        override val id: String = "wikipage"
        override val name: Fullname = Fullname("wikipage")
    }

    @Serializable
    @SerialName("more")
    data class More(val data: MoreData) : Thing() {
        override val id: String = data.id
        override val name: Fullname = data.name
    }

    @Serializable
    @SerialName("LabeledMulti")
    data class Multi(val data: MultiData) : Thing() {
        override val id: String = data.name.name
        override val name: Fullname = data.name
    }

}

@Serializable
data class WikiPageData(
    @SerialName("content_md") val contentMd: String,
    @SerialName("content_html") val contentHtml: String,
    @SerialName("revision_by") val revision: Thing.User,
    @SerialName("revision_date") val revisionDate: Double,
    @SerialName("revision_id") val revisionId: String? = null,
    @SerialName("revisions_reason") val revisionsReason: String? = null,
    @SerialName("may_revise") val mayRevise: Boolean,
)

@Serializable
data class ModeratorInfo(
    @SerialName("name") val username: String,
    @SerialName("mod_permissions") val modPermissions: List<String>,
    @SerialName("author_flair_text") val authorFlairText: String? = null,
    @SerialName("author_flair_css_class") val authorFlairCssClass: String? = null,
    @SerialName("date") val data: Double,
    @SerialName("id") val fullname: Fullname,
)

fun emptyListing(): Thing.Listing<Thing> {
    return Thing.Listing(data = ListingData())
}

@Serializable
data class MoreData(
    val count: Int,
    val id: String,
    @SerialName("parent_id") val parentId: Fullname,
    val depth: Int,
    val children: List<String>,
) {
    // More name is not necessarily unique:
    // - it sometimes return a name of "t1__"
    // - the depth is not always the same (ie when seeing more responses after depth 10)
    val name: Fullname get() = Fullname("more_${parentId}_${children.hashCode()}")
}
