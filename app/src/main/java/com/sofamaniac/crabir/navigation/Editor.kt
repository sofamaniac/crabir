package com.sofamaniac.crabir.navigation

import com.sofamaniac.crabir.navigation.routes.CrosspostCreatorRoute
import com.sofamaniac.crabir.navigation.routes.DraftsRoute
import com.sofamaniac.crabir.navigation.routes.MessageEditorRoute
import com.sofamaniac.crabir.navigation.routes.PostCreatorRoute
import com.sofamaniac.crabir.navigation.routes.TextEditorRoute
import com.sofamaniac.crabir.ui.drafts.DraftsView
import com.sofamaniac.crabir.ui.editor.TextEditor
import com.sofamaniac.crabir.ui.editor.crosspostEditor.CrosspostCreator
import com.sofamaniac.crabir.ui.editor.postEditor.PostCreator
import com.sofamaniac.crabir.ui.inbox.MessageEditor
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation


@OptIn(KoinExperimentalAPI::class)
val editorNavigationModule = module {
    navigation<PostCreatorRoute> { route ->
        val navigator = LocalNavController.current
        PostCreator(
            kind = route.kind,
            communitySlug = route.communityNamePrefixed,
            draftId = route.draftId,
            onDismissRequest = { navigator?.goBack() }
        )
    }
    navigation<CrosspostCreatorRoute> { route ->
        CrosspostCreator(route.post)
    }
    navigation<MessageEditorRoute> { route ->
        MessageEditor(parent = route.parent, dest = route.dest)
    }
    navigation<TextEditorRoute> { route ->
        TextEditor(route.name, route.initial)
    }
    navigation<DraftsRoute> {
        DraftsView()
    }
}
