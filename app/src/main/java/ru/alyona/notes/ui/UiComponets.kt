package ru.alyona.notes.ui

import android.R
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.alyona.notes.ui.theme.NotesTheme
import ru.alyona.notes.domain.database.Note

@Composable
fun NewNotePanel(
    modifier: Modifier = Modifier,
    note: Note? = null,
    onSaveNote: (Note?, String, String) -> Unit = { _, _, _ -> },
    onCancelEdit: () -> Unit = {}
) {
    var title by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }

    LaunchedEffect(note?.id) {
        title = note?.title ?: ""
        text = note?.text ?: ""
    }

    Surface(modifier = modifier) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Заголовок") }
            )

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Текст заметки") }
            )

            Button(
                onClick = {
                    if (title.isNotBlank() || text.isNotBlank()) {
                        onSaveNote(note, title, text)
                    }
                }
            ) {
                Text(
                    if (note == null) "Добавить заметку"
                    else "Сохранить изменения"
                )
            }

            if (note != null) {
                TextButton(onClick = onCancelEdit) {
                    Text("Отмена")
                }
            }
        }
    }
}

@Preview
@Composable
fun NewNotePanelPreview(){
    NotesTheme(darkTheme = true){
        NewNotePanel(Modifier.fillMaxSize())
    }
}


@Composable
fun NoteCard(
    note: Note,
    modifier: Modifier = Modifier,
    onDeleteNote: (Note) -> Unit = {},
    onClick: (Note) -> Unit = {},
    onLongClick: (Note) -> Unit = {},
    isSelected: Boolean = false,
    selectionMode: Boolean = false,
    onSelectionChange: (Note) -> Unit = {}
) {
    Surface(
        modifier = modifier.combinedClickable(
            onClick = {
                if (selectionMode) {
                    onSelectionChange(note)
                } else {
                    onClick(note)
                }
            },
            onLongClick = {
                onLongClick(note)
            }
        ),
        color = if (isSelected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectionMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = {
                        onSelectionChange(note)
                    }
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    note.title,
                    fontSize = 20.sp
                )

                HorizontalDivider(thickness = 1.dp)

                Text(note.text)
            }

            if (!selectionMode) {
                TextButton(
                    onClick = { onDeleteNote(note) },
                    modifier = Modifier.padding(4.dp)
                ) {
                    Text(
                        stringResource(
                            ru.alyona.notes.R.string.delete_note
                        )
                    )
                }
            }
        }
    }
}


@Preview
@Composable
fun NoteCardPreview(){
    NotesTheme(darkTheme = true) {
        NoteCard(
            Note(0, "Header", "Text"),
        )
    }
}