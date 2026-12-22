package com.evolutionarysoftwares.vmathebula.justpoetry.ui.component

import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.evolutionarysoftwares.vmathebula.justpoetry.R

@Composable
fun SaveButton(
    isSaved: Boolean,
    onSavedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    IconToggleButton(checked = isSaved, onCheckedChange = onSavedChange, modifier = modifier) {
        Icon(
            painterResource(if (isSaved) R.drawable.ic_favourite_filled else R.drawable.ic_favourite),
            contentDescription = label,
            tint = if (isSaved) MaterialTheme.colorScheme.secondary else LocalContentColor.current,
        )
    }
}
