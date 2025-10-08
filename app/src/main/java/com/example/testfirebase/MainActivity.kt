package com.example.testfirebase

                import android.os.Bundle
                import androidx.activity.ComponentActivity
                import androidx.activity.compose.setContent
                import androidx.activity.enableEdgeToEdge
                import androidx.activity.viewModels
                import androidx.compose.foundation.layout.Column
                import androidx.compose.foundation.layout.Row
                import androidx.compose.foundation.layout.Spacer
                import androidx.compose.foundation.layout.fillMaxWidth
                import androidx.compose.foundation.layout.height
                import androidx.compose.foundation.layout.padding
                import androidx.compose.foundation.layout.width
                import androidx.compose.foundation.lazy.LazyColumn
                import androidx.compose.foundation.lazy.items
                import androidx.compose.material3.AlertDialog
                import androidx.compose.material3.Button
                import androidx.compose.material3.Card
                import androidx.compose.material3.MaterialTheme
                import androidx.compose.material3.OutlinedTextField
                import androidx.compose.material3.Text
                import androidx.compose.material3.TextButton
                import androidx.compose.runtime.Composable
                import androidx.compose.runtime.getValue
                import androidx.compose.runtime.livedata.observeAsState
                import androidx.compose.runtime.mutableStateOf
                import androidx.compose.runtime.remember
                import androidx.compose.runtime.setValue
                import androidx.compose.ui.Modifier
                import androidx.compose.ui.tooling.preview.Preview
                import androidx.compose.ui.unit.dp
                import com.example.testfirebase.data.model.Note
                import com.example.testfirebase.ui.theme.TestFireBaseTheme

                class MainActivity : ComponentActivity() {
                    private val noteViewModel: NoteViewModel by viewModels()
                    override fun onCreate(savedInstanceState: Bundle?) {
                        super.onCreate(savedInstanceState)
                        enableEdgeToEdge()
                        setContent {
                            MaterialTheme{
                                NotesScreen(noteViewModel)
                            }
                        }
                        noteViewModel.fetchNotes()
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
                    TestFireBaseTheme {
                        Greeting("Android")
                    }
                }

                @Composable
                fun NotesScreen(noteViewModel: NoteViewModel){
                    val notes by noteViewModel.notes.observeAsState(emptyList())
                    var title by remember { mutableStateOf("") }
                    var content by remember { mutableStateOf("") }
                    var noteToEdit by remember { mutableStateOf<Note?>(null) }

                    if (noteToEdit != null) {
                        EditNoteDialog(
                            note = noteToEdit!!,
                            onDismiss = { noteToEdit = null },
                            onSave = { updatedNote ->
                                noteViewModel.updateNote(updatedNote.id!!, updatedNote)
                                noteToEdit = null
                            }
                        )
                    }

                    Column(modifier=Modifier.padding(16.dp)){
                        Spacer(modifier=Modifier.height(25.dp))
                        Text(text="Tambah Catatan Baru", style= MaterialTheme.typography.titleLarge)
                        Spacer(modifier=Modifier.height(8.dp))
                        OutlinedTextField(value=title,
                            onValueChange={title=it},
                            label={Text("Judul")},
                            modifier = Modifier.fillMaxWidth())
                        Spacer(modifier=Modifier.height(8.dp))
                        OutlinedTextField(value=content,
                            onValueChange={content=it},
                            label={Text("Isi Catatan")},
                            modifier = Modifier.fillMaxWidth())
                        Spacer(modifier=Modifier.height(16.dp))
                        Button(onClick={if(title.isNotBlank()&&content.isNotBlank()){
                            noteViewModel.addNote(Note(title = title, content = content))
                            title=""
                            content=""
                        }
                        }){
                            Text("Simpan Catatan")
                        }
                        Spacer(modifier=Modifier.height(16.dp))
                        Text(text="Daftar Catatan", style= MaterialTheme.typography.titleLarge)
                        Spacer(modifier=Modifier.height(8.dp))

                        LazyColumn {
                            items(notes) { note ->
                                Card(modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp)) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text(text = note.title, style = MaterialTheme.typography.titleMedium)
                                        Text(text = note.content, style = MaterialTheme.typography.bodyMedium)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row {
                                            Button(onClick = {
                                                noteToEdit = note
                                            }) {
                                                Text("Edit")
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Button(onClick = {
                                                noteViewModel.deleteNote(note.id!!)
                                            }) {
                                                Text("Hapus")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                @Composable
                fun EditNoteDialog(
                    note: Note,
                    onDismiss: () -> Unit,
                    onSave: (Note) -> Unit
                ) {
                    var title by remember { mutableStateOf(note.title) }
                    var content by remember { mutableStateOf(note.content) }

                    AlertDialog(
                        onDismissRequest = onDismiss,
                        title = { Text("Edit Catatan") },
                        text = {
                            Column {
                                OutlinedTextField(
                                    value = title,
                                    onValueChange = { title = it },
                                    label = { Text("Judul") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = content,
                                    onValueChange = { content = it },
                                    label = { Text("Isi Catatan") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        },
                        confirmButton = {
                            Button(onClick = {
                                if (title.isNotBlank() && content.isNotBlank()) {
                                    onSave(note.copy(title = title, content = content))
                                }
                            }) {
                                Text("Simpan")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = onDismiss) {
                                Text("Batal")
                            }
                        }
                    )
                }