package com.mindsilence.game.feature.menu // Menu UI snapshot.

import androidx.compose.runtime.Immutable // Stable for Compose equality.

/** Which How to train dialog is open, if any. */
enum class HowToTrainDialog { // One dialog at a time; Hidden means none.
    Hidden, // No How to train overlay.
    Silence, // Info for Mind Silence Training.
    Positive, // Info for Mind Positive Training.
} // End HowToTrainDialog.

/** Menu screen state: which How to train dialog is shown. */
@Immutable // Skip recomposition when the dialog kind is unchanged.
data class MenuUiState( // Dialog kind only; training navigation is an effect.
    val howToTrainDialog: HowToTrainDialog = HowToTrainDialog.Hidden, // Hidden until an info button.
) // End MenuUiState.
