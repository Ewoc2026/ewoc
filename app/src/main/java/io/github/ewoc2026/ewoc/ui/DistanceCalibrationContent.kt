package io.github.ewoc2026.ewoc.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.ewoc2026.ewoc.DistanceCalibration
import io.github.ewoc2026.ewoc.DistanceCalibrationAction
import io.github.ewoc2026.ewoc.DistanceCalibrationDialog
import io.github.ewoc2026.ewoc.DistanceCalibrationError
import io.github.ewoc2026.ewoc.DistanceCalibrationUiState
import io.github.ewoc2026.ewoc.R

/** Small section shared by the existing phone and tablet device-setting layouts. */
@Composable
internal fun DistanceSettingsSection(
    state: DistanceCalibrationUiState,
    onAction: (DistanceCalibrationAction) -> Unit,
) {
    SectionCard(title = stringResource(R.string.distance_settings_title)) {
        Text(stringResource(
            R.string.distance_multiplier_value,
            DistanceCalibration.formatMultiplier(state.settings.multiplier),
        ))
        Text(
            stringResource(R.string.distance_effect_hint),
            style = MaterialTheme.typography.bodySmall,
        )
        OutlinedButton(
            onClick = { onAction(DistanceCalibrationAction.OpenSettings) },
            modifier = Modifier.fillMaxWidth().testTag("distance_settings_action"),
        ) {
            Text(stringResource(
                if (state.settings.calibrated) R.string.distance_edit else R.string.distance_calibrate,
            ))
        }
    }
}

/** Keeps fields scrollable above the keyboard even in short physical-phone windows. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DistanceCalibrationDialogContent(
    state: DistanceCalibrationUiState,
    onAction: (DistanceCalibrationAction) -> Unit,
) {
    val mode = state.dialog ?: return
    val calibrating = mode == DistanceCalibrationDialog.CALIBRATE
    val title = stringResource(if (calibrating) R.string.distance_calibration_title else R.string.distance_multiplier_title)
    Dialog(
        onDismissRequest = { onAction(DistanceCalibrationAction.Dismiss) },
        properties = DialogProperties(decorFitsSystemWindows = false),
    ) {
        BoxWithConstraints(Modifier.windowInsetsPadding(WindowInsets.safeDrawing).imePadding()) {
            // Material AlertDialog's fixed padding can leave no body space above Samsung's IME.
            val compact = maxHeight < 240.dp
            Surface(
                modifier = Modifier.fillMaxWidth().testTag("distance_calibration_dialog")
                    .semantics { paneTitle = title },
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Column(Modifier.padding(horizontal = if (compact) 16.dp else 24.dp,
                    vertical = if (compact) 8.dp else 24.dp)) {
                    Column(
                        modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
                    ) {
                        // In short windows the title scrolls with the fields, leaving actions reachable.
                        Text(
                            title,
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.semantics { heading() },
                        )
                        if (calibrating) {
                            Text(stringResource(R.string.distance_calibration_hint))
                            TextButton(
                                onClick = { onAction(DistanceCalibrationAction.OpenMultiplierEditor) },
                                modifier = Modifier.testTag("distance_enter_multiplier"),
                            ) { Text(stringResource(R.string.distance_enter_multiplier)) }
                            DistanceNumberField(
                                value = state.ewocDistanceMetersInput,
                                label = stringResource(R.string.distance_ewoc_meters),
                                tag = "distance_ewoc_meters",
                                keyboardType = KeyboardType.Number,
                                onValueChange = { onAction(DistanceCalibrationAction.EwocDistanceChanged(it)) },
                            )
                            DistanceNumberField(
                                value = state.referenceDistanceMetersInput,
                                label = stringResource(R.string.distance_reference_meters),
                                tag = "distance_reference_meters",
                                keyboardType = KeyboardType.Number,
                                onValueChange = { onAction(DistanceCalibrationAction.ReferenceDistanceChanged(it)) },
                            )
                            Text(stringResource(R.string.distance_comparison_guidance))
                        } else {
                            Text(stringResource(R.string.distance_multiplier_hint, DistanceCalibration.formatMultiplier(1.0)))
                            DistanceNumberField(
                                value = state.multiplierInput,
                                label = stringResource(R.string.distance_multiplier_label),
                                tag = "distance_multiplier_input",
                                keyboardType = KeyboardType.Decimal,
                                onValueChange = { onAction(DistanceCalibrationAction.MultiplierChanged(it)) },
                            )
                        }
                        state.proposedMultiplier?.let { multiplier ->
                            Text(
                                stringResource(R.string.distance_preview, DistanceCalibration.formatMultiplier(multiplier)),
                                modifier = Modifier.testTag("distance_multiplier_preview"),
                            )
                            if (!calibrating) {
                                val trainerMeters = 10_000
                                val correctedMeters = requireNotNull(DistanceCalibration.correctedMeters(trainerMeters, multiplier))
                                Column(
                                    modifier = Modifier.testTag("distance_example"),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(stringResource(R.string.distance_example_title), style = MaterialTheme.typography.titleSmall)
                                    Text(stringResource(R.string.distance_example_trainer, DistanceCalibration.formatMeters(trainerMeters)))
                                    Text(
                                        stringResource(R.string.distance_example_ewoc, DistanceCalibration.formatMeters(correctedMeters)),
                                        modifier = Modifier.testTag("distance_example_result"),
                                    )
                                }
                            }
                        }
                        state.validationError?.let { error ->
                            Text(
                                stringResource(when (error) {
                                    DistanceCalibrationError.INVALID_DISTANCES -> R.string.distance_invalid_distances
                                    DistanceCalibrationError.COMPARISON_OUT_OF_RANGE -> R.string.distance_invalid_comparison_factor
                                    DistanceCalibrationError.INVALID_MULTIPLIER -> R.string.distance_invalid_multiplier
                                }),
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.testTag("distance_validation_error"),
                            )
                        }
                        if (!calibrating) Text(stringResource(R.string.distance_effect_hint))
                    }
                    FlowRow(
                        modifier = Modifier.fillMaxWidth().padding(top = if (compact) 4.dp else 16.dp),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(
                            onClick = { onAction(DistanceCalibrationAction.Dismiss) },
                            modifier = Modifier.testTag("distance_dismiss"),
                        ) { Text(stringResource(if (calibrating) R.string.distance_skip else R.string.distance_cancel)) }
                        TextButton(
                            onClick = { onAction(DistanceCalibrationAction.Save) },
                            modifier = Modifier.testTag("distance_save"),
                        ) { Text(stringResource(R.string.distance_save)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun DistanceNumberField(
    value: String,
    label: String,
    tag: String,
    keyboardType: KeyboardType,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth().testTag(tag),
    )
}
