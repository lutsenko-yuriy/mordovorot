package web.scenario

import kotlin.test.Test

/** GH-382: a result link met at launch, and during the first-launch tutorial (docs/ANALYTICS_EVENTS.md, section GH-382). */
class WebSharedResultStartupScenarioTest {

    @Test
    fun aVisitWithAResultLinkStartsTheRace() = webTest {
        // A launch with a result link opens the explanation and Start begins the race.
        // TODO: 1. Launch with a result link.
        // TODO: 2. The explanation opens, and no restore prompt appears.
        // TODO: 3. Press Start speedrun: the race begins.
    }

    @Test
    fun cancelAtLaunchGoesOnToTheRestoreOffer() = webTest {
        // Cancel at launch lets the usual startup go on to the restore offer.
        // TODO: 1. Launch with a result link and saves.
        // TODO: 2. Cancel in the explanation.
        // TODO: 3. `Restore a saved game?` opens.
    }

    @Test
    fun cancelAtLaunchWithoutSavesOpensThePicker() = webTest {
        // Cancel at launch with no saves opens the size picker.
        // TODO: 1. Launch with a result link and no saves.
        // TODO: 2. Cancel in the explanation.
        // TODO: 3. The size picker opens.
    }

    @Test
    fun aFirstLaunchShowsTheTutorialFirst() = webTest {
        // On a first launch the tutorial runs first and the link waits.
        // TODO: 1. Launch for the first time with a result link.
        // TODO: 2. The tutorial runs, and the link stays in the address.
        // TODO: 3. Skip the tutorial: the explanation opens.
    }

    @Test
    fun theLinkWaitsThroughTheTutorialsEnd() = webTest {
        // Completing the tutorial opens the waiting link's explanation.
        // TODO: 1. Launch for the first time with a result link.
        // TODO: 2. Complete the tutorial.
        // TODO: 3. The explanation opens after step 6.
    }

    @Test
    fun skipThenCancelKeepsTheTutorialBoard() = webTest {
        // Cancel after Skip keeps the tutorial's board as the game.
        // TODO: 1. Skip the tutorial.
        // TODO: 2. Cancel in the explanation.
        // TODO: 3. The tutorial board stays the game.
    }
}
