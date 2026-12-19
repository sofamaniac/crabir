package com.sofamaniac.crabir

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sofamaniac.crabir.data.remote.utils.fromHtml
import com.sofamaniac.crabir.domain.model.RichtextDocument
import com.sofamaniac.crabir.domain.repository.SubredditRepository
import com.sofamaniac.crabir.navigation.LocalNavController
import com.sofamaniac.crabir.navigation.routes.WikiPageRoute
import com.sofamaniac.crabir.ui.components.BackButton
import com.sofamaniac.crabir.ui.components.ListItem
import com.sofamaniac.crabir.ui.components.ThemedDialog
import com.sofamaniac.crabir.ui.richtext.Richtext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel
import org.koin.core.parameter.parametersOf

@KoinViewModel
class WikiPageViewModel(
    private val repo: SubredditRepository,
    @InjectedParam val subreddit: String,
    @InjectedParam val page: String,
) : ViewModel() {
    val content: MutableStateFlow<String?> = MutableStateFlow(null)
    val error: MutableStateFlow<String?> = MutableStateFlow(null)
    val pages: MutableStateFlow<List<String>?> = MutableStateFlow(null)

    init {
        viewModelScope.launch {
            repo.initialize(subreddit)
            val res = repo.getWikiPage(page)
            if (res.isSuccess) {
                content.value = res.getOrThrow().data.contentHtml
            } else {
                error.value = res.exceptionOrNull()?.message
            }
        }
    }

    fun fetchPages() {
        viewModelScope.launch {
            repo.getWikiPages().onSuccess {
                pages.value = it
            }.onFailure {
                pages.value = emptyList()
            }
        }
    }
}

fun String.prefix(sequence: CharSequence) = if (startsWith(sequence)) this else "$sequence$this"

@Composable
fun WikiPage(
    subreddit: String,
    page: String,
    viewModel: WikiPageViewModel = koinViewModel { parametersOf(subreddit.prefix("/"), page) },
) {
    val navController = LocalNavController.current
    val error by viewModel.error.collectAsState()
    val content by viewModel.content.collectAsState()
    val pages by viewModel.pages.collectAsState()
    var showPageDialog by remember { mutableStateOf(false) }
    Scaffold(topBar = {
        TopAppBar(
            title = { Text("${subreddit}'s wiki") },
            navigationIcon = {
                BackButton { navController?.popBackStack() }
            },
            actions = {
                IconButton(onClick = {
                    showPageDialog = true
                    viewModel.fetchPages()
                }) {
                    Icon(
                        Icons.Default.TravelExplore,
                        contentDescription = "Display list of wiki pages"
                    )
                }
            }
        )
    }) { padding ->
        val theme = LocalTheme.current
        LazyColumn(
            modifier = Modifier
                .background(theme.cardBackground)
                .padding(horizontal = 8.dp)
        ) {
            if (error != null) {
                item { Text(error!!, modifier = Modifier.padding(padding)) }
            } else if (content != null) {
                val richtext = RichtextDocument.fromHtml(content!!)
                item {
                    Richtext(
                        richtext,
                        modifier = Modifier.padding(padding),
                        mediaMetadata = emptyMap()
                    )
                }
                item {
                    Spacer(modifier = Modifier.fillParentMaxHeight(0.3f))
                }
            }
        }
    }
    if (showPageDialog) {
        WikiPageMenu(subreddit, pages) { showPageDialog = false }
    }
}

@Composable
fun WikiPageMenu(subreddit: String, pages: List<String>?, onDismiss: () -> Unit = {}) {
    val navController = LocalNavController.current
    ThemedDialog(
        onDismissRequest = onDismiss,
        cancel = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
        title = {
            Text(
                stringResource(R.string.wiki_pages_dialog_title),
                style = MaterialTheme.typography.titleMedium
            )
        }
    ) {
        if (pages == null) {
            CircularProgressIndicator()
        } else {
            LazyColumn(modifier = Modifier.fillMaxHeight(0.6f)) {
                items(pages.size) { index ->
                    ListItem(content = { Text(pages[index]) }, onClick = {
                        navController?.navigate(WikiPageRoute(subreddit, pages[index]))
                    })
                }
            }
        }
    }
}

@Composable
fun LazyColum(content: @Composable () -> Unit) {
    TODO("Not yet implemented")
}
