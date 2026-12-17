package com.josh.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private val Background = Color(0xFF090D18)
private val SurfaceDark = Color(0xFF171F30)
private val Gold = Color(0xFFFFC247)
private data class Movie(val name: String, val category: String, val year: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("vjs_dashboard", MODE_PRIVATE)
        fun loadMovies(): List<Movie> {
            val array = JSONArray(prefs.getString("movies", "[]"))
            return (0 until array.length()).map { i ->
                val item = array.getJSONObject(i)
                Movie(item.optString("name"), item.optString("category"), item.optString("year"))
            }
        }
        fun saveMovies(movies: List<Movie>) {
            val array = JSONArray()
            movies.forEach { movie ->
                array.put(JSONObject().put("name", movie.name).put("category", movie.category).put("year", movie.year))
            }
            prefs.edit().putString("movies", array.toString()).apply()
        }
        fun loadUploads(): List<String> {
            val array = JSONArray(prefs.getString("uploads", "[]"))
            return (0 until array.length()).map { array.getString(it) }
        }
        fun saveUploads(uploads: List<String>) {
            val array = JSONArray()
            uploads.forEach { array.put(it) }
            prefs.edit().putString("uploads", array.toString()).apply()
        }

        setContent {
            var movies by remember { mutableStateOf(loadMovies()) }
            var uploads by remember { mutableStateOf(loadUploads()) }
            var selectedTab by remember { mutableStateOf("Dashboard") }
            var search by remember { mutableStateOf("") }
            var categoryFilter by remember { mutableStateOf("All") }
            var showAdd by remember { mutableStateOf(false) }
            var movieName by remember { mutableStateOf("") }
            var movieCategory by remember { mutableStateOf("Action") }
            var movieYear by remember { mutableStateOf("") }
            var error by remember { mutableStateOf("") }
            val categories = listOf("Action", "Adventure", "Comedy", "Drama", "Horror", "Romance", "Thriller", "Documentary", "Animation", "Other")
            val visible = movies.filter {
                (categoryFilter == "All" || it.category == categoryFilter) &&
                (it.name.contains(search, true) || it.year.contains(search))
            }
            val uploadPicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri != null) {
                    try {
                        contentResolver.takePersistableUriPermission(
                            uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    } catch (_: SecurityException) { }
                    val saved = uri.toString()
                    if (saved !in uploads) {
                        uploads = uploads + saved
                        saveUploads(uploads)
                    }
                }
            }

            MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = Background, surface = SurfaceDark)) {
                Surface(Modifier.fillMaxSize(), color = Background) {
                    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 22.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Movie, null, tint = Gold, modifier = Modifier.size(34.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("YOUR VJ'S", color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                                Text("DASHBOARD", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            if (selectedTab == "Library") {
                                FilledTonalButton(onClick = { showAdd = true }) {
                                    Icon(Icons.Default.Add, null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Add Movie")
                                }
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("Dashboard", "Library", "Upload").forEach { tab ->
                                val active = selectedTab == tab
                                Button(
                                    onClick = { selectedTab = tab },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (active) Gold else SurfaceDark,
                                        contentColor = if (active) Background else Color.White
                                    )
                                ) {
                                    if (tab == "Upload") {
                                        Icon(Icons.Default.UploadFile, null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                    }
                                    Text(tab, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))

                        if (selectedTab == "Dashboard") {
                            Text("WELCOME BACK, VJ!", color = Gold, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.5.sp)
                            Spacer(Modifier.height(6.dp))
                            Text("Your movie control centre", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(16.dp))
                            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF202C43)), shape = RoundedCornerShape(18.dp)) {
                                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                                    Text("YOUR VJ DASHBOARD", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                                    Spacer(Modifier.height(8.dp))
                                    Text("Manage your movies in one place.", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(6.dp))
                                    Text("Add movie details, organise categories and select video files from your phone.", color = Color.LightGray, fontSize = 13.sp)
                                    Spacer(Modifier.height(14.dp))
                                    Button(onClick = { selectedTab = "Library"; showAdd = true }) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp)); Text("ADD NEW MOVIE") }
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Text("LIBRARY OVERVIEW", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.5.sp)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SummaryCard("TOTAL MOVIES", movies.size.toString(), Modifier.weight(1f))
                                SummaryCard("CATEGORIES", movies.map { it.category }.distinct().size.toString(), Modifier.weight(1f))
                                SummaryCard("VIDEOS SELECTED", uploads.size.toString(), Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(16.dp))
                            Text("QUICK ACCESS", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.5.sp)
                            Spacer(Modifier.height(8.dp))
                            Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(14.dp)) {
                                Column(Modifier.fillMaxWidth().padding(6.dp)) {
                                    TextButton(onClick = { selectedTab = "Library" }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Movie, null, tint = Gold); Spacer(Modifier.width(10.dp)); Text("Open Movie Library", color = Color.White); Spacer(Modifier.weight(1f)); Text("›", color = Gold, fontSize = 22.sp) }
                                    Divider(color = Color(0xFF303B50))
                                    TextButton(onClick = { selectedTab = "Upload" }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.UploadFile, null, tint = Gold); Spacer(Modifier.width(10.dp)); Text("Upload a Video", color = Color.White); Spacer(Modifier.weight(1f)); Text("›", color = Gold, fontSize = 22.sp) }
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                            Text("RECENTLY ADDED", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.5.sp)
                            Spacer(Modifier.height(8.dp))
                            if (movies.isEmpty()) { Text("Your recent movies will appear here after you add them.", color = Color.LightGray, fontSize = 13.sp) }
                            else { movies.takeLast(3).asReversed().forEach { movie -> Text("•  " + movie.name + " — " + movie.category + " (" + movie.year + ")", color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(vertical = 4.dp)) } }
                            Spacer(Modifier.weight(1f))
                        } else if (selectedTab == "Library") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SummaryCard("TOTAL MOVIES", movies.size.toString(), Modifier.weight(1f))
                                SummaryCard("CATEGORIES", movies.map { it.category }.distinct().size.toString(), Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(16.dp))
                            OutlinedTextField(
                                value = search, onValueChange = { search = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Search movie name or year") },
                                leadingIcon = { Icon(Icons.Default.Search, null) },
                                singleLine = true, shape = RoundedCornerShape(14.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text("MOVIE CATEGORY", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.5.sp)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                listOf("All", "Action", "Comedy", "Drama", "Horror").forEach { category ->
                                    FilterChip(selected = categoryFilter == category, onClick = { categoryFilter = category }, label = { Text(category) })
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text("MOVIE LIBRARY  •  ${visible.size}", color = Gold, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                            Spacer(Modifier.height(8.dp))
                            if (visible.isEmpty()) {
                                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                                    Text(if (movies.isEmpty()) "No movies added yet.\nTap Add Movie to create your library." else "No movies match your search.", color = Color.LightGray)
                                }
                            } else {
                                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(visible) { movie ->
                                        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(14.dp)) {
                                            Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Box(Modifier.size(48.dp).background(Color(0xFF29354B), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Default.Movie, null, tint = Gold, modifier = Modifier.size(26.dp))
                                                }
                                                Column(Modifier.weight(1f).padding(start = 13.dp)) {
                                                    Text(movie.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                                    Text(movie.category, color = Gold, fontSize = 13.sp)
                                                    Text("Year: ${movie.year}", color = Color.LightGray, fontSize = 12.sp)
                                                }
                                                TextButton(onClick = {
                                                    movies = movies.filterNot { it == movie }
                                                    saveMovies(movies)
                                                }) { Text("Delete", color = Color(0xFFFF7777)) }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Text("UPLOAD MOVIES", color = Gold, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Choose a video from your phone to add it to your local upload list.", color = Color.LightGray, fontSize = 13.sp)
                            Spacer(Modifier.height(16.dp))
                            Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(16.dp)) {
                                Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.UploadFile, null, tint = Gold, modifier = Modifier.size(48.dp))
                                    Spacer(Modifier.height(10.dp))
                                    Text("Select a movie video", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                    Text("Supported formats depend on your phone's media picker.", color = Color.LightGray, fontSize = 12.sp)
                                    Spacer(Modifier.height(14.dp))
                                    Button(onClick = { uploadPicker.launch(arrayOf("video/*")) }) {
                                        Icon(Icons.Default.UploadFile, null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("CHOOSE VIDEO")
                                    }
                                }
                            }
                            Spacer(Modifier.height(18.dp))
                            Text("UPLOADED FILES  •  ${uploads.size}", color = Gold, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Spacer(Modifier.height(8.dp))
                            if (uploads.isEmpty()) {
                                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                                    Text("No videos selected yet.", color = Color.LightGray)
                                }
                            } else {
                                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(uploads) { savedUri ->
                                        val displayName = savedUri.substringAfterLast('/').substringBefore('?').ifBlank { "Movie video" }
                                        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(12.dp)) {
                                            Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Movie, null, tint = Gold)
                                                Text(displayName, color = Color.White, modifier = Modifier.weight(1f).padding(start = 10.dp), maxLines = 2)
                                                TextButton(onClick = {
                                                    uploads = uploads.filterNot { it == savedUri }
                                                    saveUploads(uploads)
                                                }) { Text("Remove", color = Color(0xFFFF7777)) }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Text("YOUR VJ'S DASHBOARD  •  MOVIE MANAGER", color = Color.Gray, fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp))
                    }

                    if (showAdd) {
                        AlertDialog(
                            onDismissRequest = { showAdd = false; error = "" },
                            title = { Text("Add a movie", fontWeight = FontWeight.Bold) },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(movieName, { movieName = it; error = "" }, label = { Text("Movie name") }, singleLine = true)
                                    Text("Movie category", color = Gold, fontWeight = FontWeight.Bold)
                                    var expanded by remember { mutableStateOf(false) }
                                    Box {
                                        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                                            Text(movieCategory)
                                        }
                                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                            categories.forEach { category ->
                                                DropdownMenuItem(text = { Text(category) }, onClick = { movieCategory = category; expanded = false })
                                            }
                                        }
                                    }
                                    OutlinedTextField(
                                        movieYear, { if (it.length <= 4 && it.all(Char::isDigit)) movieYear = it; error = "" },
                                        label = { Text("Movie year (e.g. 2026)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true
                                    )
                                    if (error.isNotBlank()) Text(error, color = Color.Red, fontSize = 12.sp)
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    when {
                                        movieName.isBlank() -> error = "Enter the movie name."
                                        movieYear.length != 4 -> error = "Enter a valid 4-digit year."
                                        else -> {
                                            movies = movies + Movie(movieName.trim(), movieCategory, movieYear)
                                            saveMovies(movies)
                                            movieName = ""; movieYear = ""; movieCategory = "Action"
                                            error = ""; showAdd = false
                                        }
                                    }
                                }) { Text("SAVE MOVIE", color = Gold, fontWeight = FontWeight.Bold) }
                            },
                            dismissButton = { TextButton(onClick = { showAdd = false; error = "" }) { Text("CANCEL") } },
                            containerColor = SurfaceDark, titleContentColor = Color.White, textContentColor = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = SurfaceDark), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text(label, color = Color.LightGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Gold, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}
