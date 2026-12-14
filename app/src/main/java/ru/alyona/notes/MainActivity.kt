package ru.alyona.notes

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.alyona.notes.domain.database.Note
import ru.alyona.notes.ui.MainViewModel
import ru.alyona.notes.ui.NewNotePanel
import ru.alyona.notes.ui.NoteCard
import ru.alyona.notes.ui.theme.NotesTheme


class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val notes by viewModel.notes.collectAsState(listOf())

            var selectedNote by remember {
                mutableStateOf<Note?>(null)
            }

            var selectedIds by rememberSaveable {
                mutableStateOf<Set<Long>>(emptySet())
            }

            val selectionMode = selectedIds.isNotEmpty()

            NotesTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    Column(
                        modifier = Modifier.padding(innerPadding)
                    ) {

                        if (selectionMode) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp)
                            ) {
                                Text(
                                    "Выбрано заметок: ${selectedIds.size}"
                                )

                                androidx.compose.foundation.layout.Row {
                                    androidx.compose.material3.Button(
                                        onClick = {
                                            val selectedNotes =
                                                notes.filter {
                                                    it.id in selectedIds
                                                }

                                            viewModel.deleteNotes(selectedNotes)
                                            selectedIds = emptySet()
                                        }
                                    ) {
                                        Text("Удалить выбранные")
                                    }

                                    androidx.compose.material3.TextButton(
                                        onClick = {
                                            selectedIds = emptySet()
                                        }
                                    ) {
                                        Text("Отмена")
                                    }
                                }
                            }
                        } else {
                            Button(
                                onClick = {
                                    val intent = Intent(
                                     this@MainActivity,
                                        NoteActivity::class.java
                                    )
                                    startActivity(intent)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp)
                            ) {
                            Text("Добавить заметку")
                            }
                        }


                        LazyColumn(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(notes) { note ->
                                NoteCard(
                                    note = note,

                                    isSelected = note.id in selectedIds,

                                    selectionMode = selectionMode,

                                    onClick = { clickedNote ->
                                        val intent = Intent(
                                            this@MainActivity,
                                            NoteActivity::class.java
                                        ).apply {
                                            putExtra(NoteActivity.EXTRA_NOTE_ID, clickedNote.id)
                                            putExtra(NoteActivity.EXTRA_NOTE_TITLE, clickedNote.title)
                                            putExtra(NoteActivity.EXTRA_NOTE_TEXT, clickedNote.text)
                                        }

                                        startActivity(intent)
                                    },

                                    onLongClick = { longClickedNote ->
                                        selectedNote = null
                                        selectedIds =
                                            selectedIds + longClickedNote.id
                                    },

                                    onSelectionChange = { clickedNote ->
                                        selectedIds =
                                            if (clickedNote.id in selectedIds) {
                                                selectedIds - clickedNote.id
                                            } else {
                                                selectedIds + clickedNote.id
                                            }
                                    },

                                    onDeleteNote = { deletedNote ->
                                        viewModel.deleteNote(deletedNote)

                                        if (selectedNote?.id == deletedNote.id) {
                                            selectedNote = null
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    NotesTheme {
        Greeting("Android")
    }
}