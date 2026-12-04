package web.presentation

import application.viewmodel.UiRequest

/** Answers each [UiRequest] the viewModel raises (GH-110). The `when` is exhaustive. */
internal class WebRequestRouter(private val game: WebGame) {

    suspend fun handle(request: UiRequest<*>) {
        when (request) {
            is UiRequest.ShowMessage -> {
                game.showStatus(request.text, request.loadedSave)
                request.respond(Unit)
            }
            is UiRequest.ChooseBoardSize -> request.respond(game.dialogs.chooseNewGameSize(request.origin))
            is UiRequest.ConfirmRestore -> request.respond(game.dialogs.chooseRestore(listOf(request.save)) != null)
            is UiRequest.ChooseSaveToRestore -> request.respond(game.dialogs.chooseRestore(request.saves))
            is UiRequest.ResolveUnsolvableSave ->
                request.respond(game.dialogs.resolveUnsolvable(request.save, if (request.atStartup) "startup" else "toolbar"))
            is UiRequest.ChooseFittingLabels -> request.respond(game.labels.chooseFitting(request.message))
        }
    }
}
