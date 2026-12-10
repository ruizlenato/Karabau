package com.ruizlenato.karabau.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import android.view.ContextThemeWrapper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.viewinterop.AndroidView
import androidx.emoji2.emojipicker.EmojiPickerView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ruizlenato.karabau.R
import com.ruizlenato.karabau.data.model.CreateListRequest
import com.ruizlenato.karabau.data.model.SavedListItem

@Composable
internal fun CreateListDialog(
    lists: List<SavedListItem>,
    isCreating: Boolean,
    error: String?,
    onEdit: () -> Unit,
    onDismiss: () -> Unit,
    onCreate: (CreateListRequest) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var icon by rememberSaveable { mutableStateOf("📁") }
    var description by rememberSaveable { mutableStateOf("") }
    var parentId by rememberSaveable { mutableStateOf<String?>(null) }
    var parentExpanded by rememberSaveable { mutableStateOf(false) }
    var showEmojiPicker by rememberSaveable { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val ownedLists = lists.filter { it.userRole == "owner" }
    val selectedParent = ownedLists.firstOrNull { it.id == parentId }

    AlertDialog(
        onDismissRequest = { if (!isCreating) onDismiss() },
        title = { Text(stringResource(R.string.new_list)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val chooseIconLabel = stringResource(R.string.choose_list_icon)
                    OutlinedIconButton(
                        onClick = {
                            keyboardController?.hide()
                            showEmojiPicker = true
                        },
                        enabled = !isCreating,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.offset(y = 4.dp).size(56.dp).semantics { contentDescription = chooseIconLabel }
                    ) {
                        Text(icon, style = MaterialTheme.typography.titleLarge)
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { if (it.length <= 100) { name = it; onEdit() } },
                        label = { Text(stringResource(R.string.list_name)) },
                        singleLine = true,
                        enabled = !isCreating,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { if (it.length <= 500) { description = it; onEdit() } },
                    label = { Text(stringResource(R.string.list_description_optional)) },
                    maxLines = 4,
                    enabled = !isCreating,
                    modifier = Modifier.fillMaxWidth()
                )
                if (ownedLists.isNotEmpty()) {
                    Text(stringResource(R.string.parent_list_optional), style = MaterialTheme.typography.labelLarge)
                    Box {
                        OutlinedButton(onClick = { parentExpanded = true }, enabled = !isCreating, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = selectedParent?.let { "${it.icon} ${it.name}" } ?: stringResource(R.string.no_parent),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        DropdownMenu(expanded = parentExpanded, onDismissRequest = { parentExpanded = false }) {
                            DropdownMenuItem(text = { Text(stringResource(R.string.no_parent)) }, onClick = { parentId = null; parentExpanded = false; onEdit() })
                            ownedLists.forEach { list ->
                                DropdownMenuItem(
                                    text = { Text("${list.icon} ${list.name}", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    onClick = { parentId = list.id; parentExpanded = false; onEdit() }
                                )
                            }
                        }
                    }
                }
                if (error != null) {
                    Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isCreating && name.isNotBlank() && icon.isNotBlank(),
                onClick = {
                    onCreate(CreateListRequest(
                        name = name.trim(), icon = icon.trim(),
                        description = description.trim().ifEmpty { null }, parentId = selectedParent?.id
                    ))
                }
            ) { Text(stringResource(if (isCreating) R.string.creating_list else R.string.create_list)) }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !isCreating) { Text(stringResource(R.string.cancel)) } }
    )

    if (showEmojiPicker) {
        AlertDialog(
            onDismissRequest = { showEmojiPicker = false },
            title = { Text(stringResource(R.string.choose_list_icon)) },
            text = {
                AndroidView(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 320.dp, max = 400.dp),
                    factory = { context ->
                        val theme = if (isDark) android.R.style.Theme_Material_NoActionBar else android.R.style.Theme_Material_Light_NoActionBar
                        EmojiPickerView(ContextThemeWrapper(context, theme))
                    },
                    update = { picker ->
                        picker.setOnEmojiPickedListener { item ->
                            icon = item.emoji
                            onEdit()
                            showEmojiPicker = false
                        }
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { showEmojiPicker = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}
