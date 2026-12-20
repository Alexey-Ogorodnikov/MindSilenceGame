package com.mindsilence.game.feature.menu // Menu click intents.

/** Menu user intents: start training or open/close a How to train dialog. */
sealed interface MenuUiEvent { // Screen sends these; it does not call AppViewModel.
    data object OpenTraining : MenuUiEvent // Training button; becomes NavigateToTraining.
    data object OpenFibonacciTraining : MenuUiEvent // Fibonacci button; becomes NavigateToFibonacciTraining.
    data object OpenHowToTrain : MenuUiEvent // Silence info button; opens Silence dialog.
    data object OpenHowToTrainPositive : MenuUiEvent // Positive info button; opens Positive dialog.
    data object DismissHowToTrain : MenuUiEvent // Close whichever How to train dialog is open.
} // End MenuUiEvent.
