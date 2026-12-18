package com.sofamaniac.crabir.ui.feedInfo.subreddit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sofamaniac.crabir.data.remote.dto.Thing
import com.sofamaniac.crabir.data.remote.reddit.SubscribeAction
import com.sofamaniac.crabir.domain.model.SubredditData
import com.sofamaniac.crabir.domain.repository.SubredditRepository
import com.sofamaniac.crabir.domain.repository.SubscriptionsRepository
import com.sofamaniac.crabir.ui.postFeed.subreddit.SubredditActions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class SubredditInfoViewModel(
    private val repository: SubredditRepository,
    subscriptions: SubscriptionsRepository,
    /** Subreddit's prefixed name */
    @InjectedParam subredditName: String,
) : ViewModel(), SubredditActions {

    val info: MutableStateFlow<SubredditData?> = MutableStateFlow(null)
    override val multis = subscriptions.multis
    override val moderators: StateFlow<Thing.UserListing?> = repository.moderators

    private val _showBottomSheet: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val showBottomSheet: StateFlow<Boolean> = _showBottomSheet.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initialize(subredditName)
        }
    }

    override fun favorite(target: Boolean) {
        viewModelScope.launch {
            repository.favorite(target)
        }
    }

    private fun subscribeInner(action: SubscribeAction) {
        viewModelScope.launch {
            repository.subscribe(action)
        }
    }


    override fun subscribe() {
        subscribeInner(SubscribeAction.SUBSCRIBE)
    }

    override fun unsubscribe() {
        subscribeInner(SubscribeAction.UNSUBSCRIBE)
    }

    override fun addToMulti(multi: String) {
        viewModelScope.launch {
            repository.addToMulti(multi)
        }
    }

    override fun createPost() {
        _showBottomSheet.value = true
    }

    override fun fetchModerators() {
        viewModelScope.launch {
            repository.getModerators()
        }
    }

    fun hideSheet() {
        _showBottomSheet.value = false
    }

}
