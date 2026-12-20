package com.mindsilence.game.feature.menu // Menu Route + Screen: training buttons and How to train.

import androidx.compose.foundation.layout.Arrangement // Gap between training buttons and info.
import androidx.compose.foundation.layout.Box // Centers the row on the screen.
import androidx.compose.foundation.layout.Column // Two training buttons of equal width.
import androidx.compose.foundation.layout.IntrinsicSize // Column width follows the longer label.
import androidx.compose.foundation.layout.Row // Button pair + info column.
import androidx.compose.foundation.layout.Spacer // Balance the info column so buttons stay centered.
import androidx.compose.foundation.layout.fillMaxSize // Menu fills the window.
import androidx.compose.foundation.layout.fillMaxWidth // Both buttons take the column width.
import androidx.compose.foundation.layout.padding // Horizontal inset and scaffold padding.
import androidx.compose.foundation.layout.size // Info buttons.
import androidx.compose.foundation.layout.sizeIn // Minimum training-button tap target.
import androidx.compose.foundation.layout.width // Apply IntrinsicSize.Max to the button column.
import androidx.compose.runtime.getValue // Read measured training-button width.
import androidx.compose.runtime.mutableStateOf // Hold measured training-button width.
import androidx.compose.runtime.remember // Keep the measured width across recompositions.
import androidx.compose.runtime.setValue // Write measured training-button width.
import androidx.compose.ui.layout.onSizeChanged // Gap between buttons equals the button width.
import androidx.compose.ui.platform.LocalDensity // Convert measured pixels to dp.
import androidx.compose.material3.AlertDialog // How to train copy; not a separate route.
import androidx.compose.material3.Button // Mind Silence Training and Mind Positive Training.
import androidx.compose.material3.Icon // Info glyph.
import androidx.compose.material3.IconButton // Opens How to train.
import androidx.compose.material3.MaterialTheme // Label/body styles and primary tint.
import androidx.compose.material3.Scaffold // Edge-to-edge padding for the menu.
import androidx.compose.material3.Text // Button and dialog strings from resources.
import androidx.compose.material3.TextButton // Dialog OK.
import androidx.compose.runtime.Composable // Route collects VM; Screen is stateless.
import androidx.compose.runtime.LaunchedEffect // Collect navigation effects once per VM.
import androidx.compose.ui.Alignment // Center the row.
import androidx.compose.ui.Modifier // Layout modifiers.
import androidx.compose.ui.res.painterResource // ic_info.
import androidx.compose.ui.res.stringResource // English UI strings.
import androidx.compose.ui.tooling.preview.Preview // Idle and How-to-train previews.
import androidx.compose.ui.unit.dp // Spacing and min sizes.
import androidx.lifecycle.compose.collectAsStateWithLifecycle // Menu flags, paused when stopped.
import androidx.lifecycle.viewmodel.compose.viewModel // Default MenuViewModel factory.
import com.mindsilence.game.R // strings and ic_info.
import com.mindsilence.game.ui.theme.MindSilenceTheme // Previews.

/** Menu container: collects [MenuViewModel] state/effects and maps navigation out. */
@Composable // Owns the VM; MenuScreen does not take a ViewModel.
fun MenuRoute( // AppRoute passes training lambdas; this screen never sees AppViewModel.
    onOpenTraining: () -> Unit, // Becomes AppUiEvent.OpenTraining in AppRoute.
    onOpenFibonacciTraining: () -> Unit, // Becomes AppUiEvent.OpenFibonacciTraining in AppRoute.
    modifier: Modifier = Modifier, // Host fill.
    viewModel: MenuViewModel = viewModel(), // No factory args.
) { // Start MenuRoute body.
    val state = viewModel.state.collectAsStateWithLifecycle().value // howToTrainDialog.

    LaunchedEffect(viewModel) { // Bind effects to this VM instance.
        viewModel.effects.collect { effect -> // One-shot navigation.
            when (effect) { // Classic or Fibonacci training.
                MenuUiEffect.NavigateToTraining -> onOpenTraining() // Leave menu for classic training.
                MenuUiEffect.NavigateToFibonacciTraining -> onOpenFibonacciTraining() // Leave menu for Fibonacci training.
            } // End when.
        } // End collect.
    } // End LaunchedEffect.

    MenuScreen( // Stateless layout + lambdas.
        state = state, // Dialog kind.
        onTrainingClick = { viewModel.onEvent(MenuUiEvent.OpenTraining) }, // Effect, not a state flag.
        onFibonacciTrainingClick = { viewModel.onEvent(MenuUiEvent.OpenFibonacciTraining) }, // Fibonacci effect.
        onHowToTrainClick = { viewModel.onEvent(MenuUiEvent.OpenHowToTrain) }, // Silence dialog.
        onHowToTrainPositiveClick = { viewModel.onEvent(MenuUiEvent.OpenHowToTrainPositive) }, // Positive dialog.
        onDismissHowToTrain = { viewModel.onEvent(MenuUiEvent.DismissHowToTrain) }, // Close dialog.
        modifier = modifier, // Fill the host.
    ) // End MenuScreen.
} // End MenuRoute.

/** Stateless menu layout: two training buttons, each with its own How to train dialog. */
@Composable // Dumb UI; events go out as lambdas.
fun MenuScreen( // Centered training CTAs plus info.
    state: MenuUiState, // Which HowToTrainDialog to show.
    onTrainingClick: () -> Unit, // Classic training button.
    onFibonacciTrainingClick: () -> Unit, // Positive training button.
    onHowToTrainClick: () -> Unit, // Silence info button.
    onHowToTrainPositiveClick: () -> Unit, // Positive info button.
    onDismissHowToTrain: () -> Unit, // Dialog dismiss.
    modifier: Modifier = Modifier, // From MenuRoute.
) { // Start MenuScreen body.
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding -> // Respect system insets.
        Box( // Center the controls.
            modifier = Modifier // Full pane inside the scaffold.
                .fillMaxSize() // Use the window.
                .padding(innerPadding) // Status/nav bars.
                .padding(horizontal = 24.dp), // Side inset so the row is not edge-to-edge.
            contentAlignment = Alignment.Center, // Vertical and horizontal center.
        ) { // Start centered box.
            val density = LocalDensity.current // Pixels from onSizeChanged become dp.
            var trainingButtonWidth by remember { mutableStateOf(0.dp) } // Gap equals this width after measure.
            Row( // Button pair + one info button per training CTA.
                horizontalArrangement = Arrangement.spacedBy(8.dp), // Gap between spacer, buttons, and info.
                verticalAlignment = Alignment.CenterVertically, // Info column sits with the pair.
            ) { // Start row.
                Spacer(Modifier.width(MenuInfoButtonSize)) // Same width as the info column; buttons stay screen-centered.
                Column( // Equal-width training buttons; width from the longer Positive label.
                    modifier = Modifier.width(IntrinsicSize.Max), // Column width is the longer label.
                    verticalArrangement = Arrangement.spacedBy(trainingButtonWidth), // Gap equals the button width.
                    horizontalAlignment = Alignment.CenterHorizontally, // Labels stay centered in each button.
                ) { // Start button column.
                    Button( // Primary CTA: start a classic session.
                        onClick = onTrainingClick, // OpenTraining event.
                        modifier = Modifier // Same width as the Positive button.
                            .fillMaxWidth() // Stretch to the longer label.
                            .sizeIn(minWidth = 120.dp, minHeight = 48.dp) // Comfortable tap target.
                            .onSizeChanged { size -> // After layout, gap can match the button width.
                                trainingButtonWidth = with(density) { size.height.toDp() } // Width is the short side.
                            }, // End onSizeChanged.
                    ) { // Start button content.
                        Text( // Label from strings.xml.
                            text = stringResource(R.string.menu_training), // "Mind Silence Training".
                            style = MaterialTheme.typography.labelLarge, // Button type.
                        ) // End Text.
                    } // End classic Button.
                    Button( // Positive CTA: same screen, Fibonacci lengths.
                        onClick = onFibonacciTrainingClick, // OpenFibonacciTraining event.
                        modifier = Modifier // Same width as the classic button.
                            .fillMaxWidth() // Stretch to the longer label.
                            .sizeIn(minWidth = 120.dp, minHeight = 48.dp), // Comfortable tap target.
                    ) { // Start button content.
                        Text( // Label from strings.xml.
                            text = stringResource(R.string.menu_training_fibonacci), // "Mind Positive Training".
                            style = MaterialTheme.typography.labelLarge, // Button type.
                        ) // End Text.
                    } // End Positive Button.
                } // End button column.
                Column( // One info button beside each training CTA.
                    verticalArrangement = Arrangement.spacedBy(trainingButtonWidth), // Same gap as the training buttons.
                    horizontalAlignment = Alignment.CenterHorizontally, // Icons stay in one column.
                ) { // Start info column.
                    IconButton( // How to train for Mind Silence Training.
                        onClick = onHowToTrainClick, // OpenHowToTrain.
                        modifier = Modifier.size(MenuInfoButtonSize), // 48 dp tap target.
                    ) { // Start icon button content.
                        Icon( // Info glyph.
                            painter = painterResource(R.drawable.ic_info), // Vector in res.
                            contentDescription = stringResource(R.string.menu_how_to_train_cd), // A11y name.
                            tint = MaterialTheme.colorScheme.primary, // Calm primary, not on-surface.
                        ) // End Icon.
                    } // End silence IconButton.
                    IconButton( // How to train for Mind Positive Training.
                        onClick = onHowToTrainPositiveClick, // OpenHowToTrainPositive.
                        modifier = Modifier.size(MenuInfoButtonSize), // 48 dp tap target.
                    ) { // Start icon button content.
                        Icon( // Info glyph.
                            painter = painterResource(R.drawable.ic_info), // Vector in res.
                            contentDescription = stringResource(R.string.menu_how_to_train_positive_cd), // A11y name.
                            tint = MaterialTheme.colorScheme.primary, // Calm primary, not on-surface.
                        ) // End Icon.
                    } // End positive IconButton.
                } // End info column.
            } // End Row.
        } // End Box.
    } // End Scaffold.

    when (state.howToTrainDialog) { // Dialog is overlay state, not a route.
        HowToTrainDialog.Hidden -> Unit // No overlay.
        HowToTrainDialog.Silence -> HowToTrainAlert( // Existing silence copy.
            bodyRes = R.string.how_to_train_body, // how_to_train_body.
            onDismiss = onDismissHowToTrain, // OK / scrim / Back all dismiss.
        ) // End silence dialog.
        HowToTrainDialog.Positive -> HowToTrainAlert( // Positive-thinking copy.
            bodyRes = R.string.how_to_train_positive_body, // how_to_train_positive_body.
            onDismiss = onDismissHowToTrain, // OK / scrim / Back all dismiss.
        ) // End positive dialog.
    } // End How to train branch.
} // End MenuScreen.

@Composable // Private dialog; only MenuScreen shows it.
private fun HowToTrainAlert( // Copy from strings.xml; English only.
    bodyRes: Int, // Silence or Positive body.
    onDismiss: () -> Unit, // DismissHowToTrain.
) { // Start HowToTrainAlert body.
    AlertDialog( // Material dialog; not a new destination.
        onDismissRequest = onDismiss, // Scrim and system Back.
        title = { // Dialog title slot.
            Text(text = stringResource(R.string.how_to_train_title)) // "How to train".
        }, // End title.
        text = { // Body slot.
            Text( // Session rules in English.
                text = stringResource(bodyRes), // Silence or Positive copy.
                style = MaterialTheme.typography.bodyLarge, // Readable body.
            ) // End Text.
        }, // End text.
        confirmButton = { // Single OK; no extra actions.
            TextButton(onClick = onDismiss) { // Same dismiss as scrim.
                Text(text = stringResource(R.string.ok)) // "OK".
            } // End TextButton.
        }, // End confirmButton.
    ) // End AlertDialog.
} // End HowToTrainAlert.

private val MenuInfoButtonSize = 48.dp // Each info button keeps a 48 dp tap target.

@Preview(name = "Menu", showBackground = true, showSystemUi = true) // Idle menu.
@Composable // Preview: dialog closed.
private fun MenuScreenPreview() { // Default MenuUiState.
    MindSilenceTheme { // App theme for preview chrome.
        MenuScreen( // No-op clicks.
            state = MenuUiState(), // Dialog hidden.
            onTrainingClick = {}, // Preview stub.
            onFibonacciTrainingClick = {}, // Preview stub.
            onHowToTrainClick = {}, // Preview stub.
            onHowToTrainPositiveClick = {}, // Preview stub.
            onDismissHowToTrain = {}, // Preview stub.
        ) // End MenuScreen.
    } // End theme.
} // End MenuScreenPreview.

@Preview(name = "Menu — How to train", showBackground = true, showSystemUi = true) // Dialog open.
@Composable // Preview: silence dialog shown.
private fun MenuScreenHowToTrainPreview() { // Silence dialog.
    MindSilenceTheme { // App theme for preview chrome.
        MenuScreen( // Dialog visible.
            state = MenuUiState(howToTrainDialog = HowToTrainDialog.Silence), // Opens silence copy.
            onTrainingClick = {}, // Preview stub.
            onFibonacciTrainingClick = {}, // Preview stub.
            onHowToTrainClick = {}, // Preview stub.
            onHowToTrainPositiveClick = {}, // Preview stub.
            onDismissHowToTrain = {}, // Preview stub.
        ) // End MenuScreen.
    } // End theme.
} // End MenuScreenHowToTrainPreview.

@Preview(name = "Menu — How to train positive", showBackground = true, showSystemUi = true) // Positive dialog.
@Composable // Preview: positive dialog shown.
private fun MenuScreenHowToTrainPositivePreview() { // Positive dialog.
    MindSilenceTheme { // App theme for preview chrome.
        MenuScreen( // Dialog visible.
            state = MenuUiState(howToTrainDialog = HowToTrainDialog.Positive), // Opens positive copy.
            onTrainingClick = {}, // Preview stub.
            onFibonacciTrainingClick = {}, // Preview stub.
            onHowToTrainClick = {}, // Preview stub.
            onHowToTrainPositiveClick = {}, // Preview stub.
            onDismissHowToTrain = {}, // Preview stub.
        ) // End MenuScreen.
    } // End theme.
} // End MenuScreenHowToTrainPositivePreview.
