package com.evolutionarysoftwares.vmathebula.justpoetry.ui.reader

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.evolutionarysoftwares.vmathebula.justpoetry.R
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.Appearance
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.Settings

@Composable
fun ReadingOptions(
    settings: Settings,
    onTextScaleChange: (Float) -> Unit,
    onAppearanceChange: (Appearance) -> Unit,
) {
    val textSizeLabel = stringResource(R.string.text_size)
    Column(Modifier.padding(start = 24.dp, end = 24.dp, bottom = 32.dp)) {
        Text(textSizeLabel, style = MaterialTheme.typography.titleMedium)
        Slider(
            value = settings.textScale,
            onValueChange = onTextScaleChange,
            modifier = Modifier.semantics { contentDescription = textSizeLabel },
            valueRange = 0.8f..1.6f,
            steps = 7,
        )
        Text(
            stringResource(R.string.appearance),
            Modifier.padding(top = 16.dp, bottom = 8.dp),
            style = MaterialTheme.typography.titleMedium,
        )
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            Appearance.entries.forEachIndexed { index, appearance ->
                SegmentedButton(
                    selected = appearance == settings.appearance,
                    onClick = { onAppearanceChange(appearance) },
                    shape = SegmentedButtonDefaults.itemShape(index, Appearance.entries.size),
                ) {
                    Text(stringResource(appearance.label))
                }
            }
        }
    }
}

private val Appearance.label: Int
    get() = when (this) {
        Appearance.System -> R.string.appearance_system
        Appearance.Light -> R.string.appearance_light
        Appearance.Dark -> R.string.appearance_dark
    }
