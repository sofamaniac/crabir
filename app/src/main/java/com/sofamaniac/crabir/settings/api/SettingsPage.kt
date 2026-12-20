package com.sofamaniac.crabir.settings.api

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sofamaniac.crabir.AccountConfigurationViewModel
import com.sofamaniac.crabir.R
import com.sofamaniac.crabir.ui.components.BackButton
import com.sofamaniac.crabir.ui.components.ThemedCard
import com.sofamaniac.crabir.ui.components.ThemedDialog
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun ApiSettingsPage(
    accountConfigurationViewModel: AccountConfigurationViewModel = koinViewModel(),
    navigateBack: () -> Unit,
) {
    val context = LocalContext.current
    val datastore = remember(context) { context.apiSettingsDataStore }
    val apiSettingsOpt by datastore.data.collectAsState(
        initial = null,
    )
    val scope = rememberCoroutineScope()
    fun update(transform: (ApiSettings) -> ApiSettings) {
        scope.launch {
            datastore.updateData(transform)
        }
    }
    if (apiSettingsOpt == null) {
        return
    }
    val apiSettings = apiSettingsOpt!!
    var showWarningDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.api_settings_title)) },
                navigationIcon = {
                    BackButton {
                        navigateBack()
                    }
                })
        }
    ) { innerPadding ->
        val clientIdState =
            rememberTextFieldState(initialText = apiSettings.redditClientId ?: "")
        LazyColumn(modifier = Modifier.padding(innerPadding)) {
            item {
                val redirectUriState =
                    rememberTextFieldState(initialText = apiSettings.redditRedirectUri ?: "")
                ThemedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            stringResource(R.string.client_id),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            stringResource(R.string.client_id_support),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        TextField(state = clientIdState)
                        val enabled =
                            clientIdState.text != apiSettings.redditClientId && clientIdState.text.isNotBlank()
                        TextButton(
                            enabled = enabled,
                            onClick = {
                                showWarningDialog = true
                            }) {
                            Text(stringResource(R.string.save))
                        }
                    }
                }
                ThemedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            "Redirect URI",
                            style = MaterialTheme.typography.labelLarge
                        )
                        TextField(state = redirectUriState)
                        val enabled =
                            redirectUriState.text != apiSettings.redditRedirectUri && redirectUriState.text.isNotBlank()
                        TextButton(
                            enabled = enabled,
                            onClick = {
                                update {
                                    it.copy(
                                        redditRedirectUri = redirectUriState.text.toString().trim()
                                    )
                                }
                            }) {
                            Text(stringResource(R.string.save))
                        }
                    }
                }
            }
        }
        if (showWarningDialog) {
            ThemedDialog(
                onDismissRequest = { showWarningDialog = false },
                cancel = {
                    TextButton(onClick = {
                        showWarningDialog = false
                    }) {
                        Text(stringResource(R.string.cancel))
                    }
                },
                confirm = {
                    TextButton(onClick = {
                        showWarningDialog = false
                        update {
                            it.copy(
                                redditClientId = clientIdState.text.toString().trim()
                            )
                        }
                        accountConfigurationViewModel.removeAll()
                    }) {
                        Text(stringResource(R.string._continue))
                    }
                }) {
                Text("Changing the client ID will remove all connected accounts")
            }
        }
    }
}
