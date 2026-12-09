package com.ruizlenato.karabau.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.ruizlenato.karabau.R
import com.ruizlenato.karabau.data.model.canAcceptBookmarks
import com.ruizlenato.karabau.data.model.listDisplayName
import com.ruizlenato.karabau.ui.viewmodel.ListOptions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BookmarkListPicker(
    options: ListOptions,
    selectedListId: String?,
    onSelect: (String?) -> Unit,
    onRetry: () -> Unit,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }
    val allLists = (options as? ListOptions.Ready)?.lists.orEmpty()
    val lists = allLists.filter { it.canAcceptBookmarks() }
    val selectedName = lists.firstOrNull { it.id == selectedListId }?.let { listDisplayName(it, allLists) }
        ?: stringResource(if (selectedListId == null) R.string.no_list else R.string.selected_list_unavailable)
    val fieldState = remember(selectedName) { TextFieldState(selectedName) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { if (options is ListOptions.Ready && enabled) expanded = it }) {
        OutlinedTextField(
            state = fieldState,
            readOnly = true,
            enabled = enabled && options is ListOptions.Ready,
            label = { Text(stringResource(R.string.list_optional)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            lineLimits = TextFieldLineLimits.SingleLine,
            supportingText = {
                Column {
                    when (options) {
                        ListOptions.Loading -> Text(stringResource(R.string.loading_lists))
                        is ListOptions.Failed -> TextButton(onClick = onRetry) { Text(stringResource(R.string.retry_loading_lists)) }
                        is ListOptions.Ready -> if (lists.isEmpty()) Text(stringResource(R.string.no_editable_lists))
                    }
                    if (selectedListId != null && options !is ListOptions.Loading && lists.none { it.id == selectedListId }) {
                        TextButton(onClick = { onSelect(null) }) { Text(stringResource(R.string.clear_list_selection)) }
                    }
                }
            }
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text(stringResource(R.string.no_list)) }, onClick = { onSelect(null); expanded = false })
            lists.forEach { list ->
                DropdownMenuItem(text = { Text("${list.icon} ${listDisplayName(list, allLists)}") }, onClick = { onSelect(list.id); expanded = false })
            }
        }
    }
}
