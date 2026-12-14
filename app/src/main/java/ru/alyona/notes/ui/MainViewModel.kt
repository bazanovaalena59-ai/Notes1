package ru.alyona.notes.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import ru.alyona.notes.domain.database.Note
import ru.alyona.notes.domain.database.NoteDatabase

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val db: NoteDatabase = NoteDatabase.getInstance(app.applicationContext)
    private val noteDao = db.noteDao()

    val notes: Flow<List<Note>> = noteDao.getAll()

    fun saveNote(title: String, text: String){
        Note(title = title, text = text).also{ note ->
            viewModelScope.launch {
                noteDao.insert(note)
            }
        }
    }

    fun deleteNote(note: Note){
        viewModelScope.launch {
            noteDao.delete(note)
        }
    }

    fun updateNote(note: Note) {
        viewModelScope.launch {
            noteDao.update(note)
        }
    }

    fun deleteNotes(notes: List<Note>) {
        viewModelScope.launch {
            noteDao.deleteNotes(notes)
        }
    }
}