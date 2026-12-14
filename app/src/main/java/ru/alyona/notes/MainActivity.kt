package ru.alyona.notes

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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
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

            NotesTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    Column(
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        NewNotePanel(
                            modifier = Modifier.fillMaxWidth(),
                            note = selectedNote,
                            onSaveNote = { note, title, text ->

                                if (note == null) {
                                    viewModel.saveNote(title, text)
                                } else {
                                    viewModel.updateNote(
                                        note.copy(
                                            title = title,
                                            text = text
                                        )
                                    )
                                }

                                selectedNote = null
                            },
                            onCancelEdit = {
                                selectedNote = null
                            }
                        )

                        LazyColumn(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(notes) { note ->
                                NoteCard(
                                    note = note,
                                    onDeleteNote = { deletedNote ->
                                        viewModel.deleteNote(deletedNote)

                                        if (selectedNote?.id == deletedNote.id) {
                                            selectedNote = null
                                        }
                                    },
                                    onClick = { clickedNote ->
                                        selectedNote = clickedNote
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