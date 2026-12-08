@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.arslan.prayerbar.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.arslan.prayerbar.R
import com.arslan.prayerbar.carrier.CarrierTemplate
import com.arslan.prayerbar.prayer.TemplateToken
import java.util.Locale

/**
 * The template editor every text surface shares: a field, the ready-made templates, and a chip per
 * token that appends it. Presets are matched against the current value, so picking one shows as
 * selected until the text is edited by hand.
 */
@Composable
fun TemplateField(
    value: String,
    onValueChange: (String) -> Unit,
    locale: Locale,
    modifier: Modifier = Modifier,
) {
    // The stored value round-trips through DataStore asynchronously, so typing straight into it
    // drops keys and resets the cursor. Edit a local copy; adopt the stored value only while the
    // field isn't being typed in (e.g. first load). Presets and chips write the local copy too.
    var field by remember { mutableStateOf(TextFieldValue(value, TextRange(value.length))) }
    var focused by remember { mutableStateOf(false) }
    var seen by remember { mutableStateOf(value) }
    if (value != seen) {
        seen = value
        if (!focused && field.text != value) field = TextFieldValue(value, TextRange(value.length))
    }
    fun set(text: String, selection: TextRange = TextRange(text.length)) {
        field = TextFieldValue(text, selection)
        onValueChange(text)
    }
    OutlinedTextField(
        value = field,
        onValueChange = {
            val changed = it.text != field.text
            field = it
            if (changed) onValueChange(it.text)
        },
        singleLine = true,
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused },
    )
    Label(stringResource(R.string.format_presets))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CarrierTemplate.presetsFor(locale).forEach { preset ->
            FilterChip(
                selected = field.text == preset,
                onClick = { set(preset) },
                label = { Text(preset) },
            )
        }
    }
    Label(stringResource(R.string.format_tokens))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TemplateToken.entries.forEach { token ->
            val spelling = token.spelling(locale)
            AssistChip(
                onClick = {
                    // Insert at the cursor rather than always appending.
                    val sel = field.selection
                    val text = field.text.replaceRange(sel.min, sel.max, spelling)
                    set(text, TextRange(sel.min + spelling.length))
                },
                label = { Text(spelling) },
            )
        }
    }
}

@Composable
private fun Label(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
