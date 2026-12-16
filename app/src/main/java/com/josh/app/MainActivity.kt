package com.josh.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF090D18)
private val Panel = Color(0xFF171F30)
private val Gold = Color(0xFFFFC247)
private data class Film(val title:String, val genre:String, val year:String, val description:String)

private val films = listOf(
    Film("The Last Horizon","Adventure","2025","A crew sets out on a journey beyond the known world."),
    Film("Midnight Run","Action","2024","A courier races through the city to protect a mysterious package."),
    Film("Hidden Truth","Drama","2025","A family discovers secrets that change everything."),
    Film("Wild Kingdom","Adventure","2023","An unforgettable journey through the natural world."),
    Film("Code Breaker","Thriller","2024","A young analyst uncovers a dangerous digital conspiracy."),
    Film("Laugh Out Loud","Comedy","2023","Friends turn an ordinary weekend into total chaos.")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("josh", MODE_PRIVATE)
        setContent {
            var query by remember { mutableStateOf("") }
            var genre by remember { mutableStateOf("All") }
            var selected by remember { mutableStateOf<Film?>(null) }
            var watchlist by remember { mutableStateOf(prefs.getStringSet("saved", emptySet())!!.toSet()) }
            val filtered = films.filter { (genre == "All" || it.genre == genre) &&
                (it.title.contains(query,true) || it.description.contains(query,true)) }
            MaterialTheme(colorScheme = darkColorScheme(primary=Gold, background=Ink, surface=Panel)) {
                Surface(Modifier.fillMaxSize(), color=Ink) {
                    if (selected == null) {
                        Column(Modifier.fillMaxSize().padding(20.dp)) {
                            Text("JOSH APP", color=Gold, fontSize=13.sp, fontWeight=FontWeight.Bold, letterSpacing=3.sp)
                            Text("Movies for your moments.", color=Color.White, fontSize=27.sp, fontWeight=FontWeight.ExtraBold)
                            Spacer(Modifier.height(18.dp))
                            OutlinedTextField(query,{query=it}, modifier=Modifier.fillMaxWidth(),
                                placeholder={Text("Search movies")}, leadingIcon={Icon(Icons.Default.Search,null)},
                                singleLine=true, shape=RoundedCornerShape(16.dp))
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                listOf("All","Action","Adventure","Drama","Comedy","Thriller").forEach {
                                    FilterChip(selected=genre==it,onClick={genre=it},label={Text(it)})
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text("DISCOVER", color=Gold, fontWeight=FontWeight.Bold, letterSpacing=2.sp)
                            LazyColumn(verticalArrangement=Arrangement.spacedBy(12.dp)) {
                                items(filtered) { film ->
                                    Card(Modifier.fillMaxWidth().clickable { selected=film }, colors=CardDefaults.cardColors(containerColor=Panel)) {
                                        Row(Modifier.padding(16.dp), verticalAlignment=Alignment.CenterVertically) {
                                            Box(Modifier.size(68.dp,88.dp).background(Color(0xFF29354B),RoundedCornerShape(10.dp)),contentAlignment=Alignment.Center) {
                                                Text("▶",color=Gold,fontSize=25.sp)
                                            }
                                            Column(Modifier.weight(1f).padding(start=14.dp)) {
                                                Text(film.title,color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold)
                                                Text("${film.genre} • ${film.year}",color=Gold,fontSize=12.sp)
                                                Text(film.description,color=Color.LightGray,fontSize=13.sp,maxLines=2)
                                            }
                                            IconButton(onClick={
                                                val next=watchlist.toMutableSet()
                                                if(!next.add(film.title)) next.remove(film.title)
                                                watchlist=next
                                                prefs.edit().putStringSet("saved",next).apply()
                                            }) { Icon(Icons.Default.Bookmark,null,tint=if(film.title in watchlist) Gold else Color.Gray) }
                                        }
                                    }
                                }
                            }
                            Text("MY WATCHLIST: ${watchlist.size} saved",color=Gold,modifier=Modifier.padding(top=8.dp))
                        }
                    } else {
                        Column(Modifier.fillMaxSize().padding(22.dp)) {
                            IconButton(onClick={selected=null}) { Icon(Icons.Default.ArrowBack,"Back",tint=Gold) }
                            Spacer(Modifier.height(28.dp))
                            Box(Modifier.fillMaxWidth().height(220.dp).background(Panel,RoundedCornerShape(22.dp)),contentAlignment=Alignment.Center) {
                                Text("▶",color=Gold,fontSize=64.sp)
                            }
                            Spacer(Modifier.height(24.dp))
                            Text(selected!!.title,color=Color.White,fontSize=28.sp,fontWeight=FontWeight.Bold)
                            Text("${selected!!.genre} • ${selected!!.year}",color=Gold)
                            Spacer(Modifier.height(12.dp))
                            Text(selected!!.description,color=Color.LightGray,fontSize=16.sp)
                            Spacer(Modifier.height(22.dp))
                            Text("Movie preview",color=Gold,fontWeight=FontWeight.Bold)
                            Text("This demo catalogue uses sample titles. Add your licensed movie video URLs to enable playback.",color=Color.LightGray)
                            Spacer(Modifier.height(20.dp))
                            Button(onClick={
                                val next=watchlist.toMutableSet()
                                if(!next.add(selected!!.title)) next.remove(selected!!.title)
                                watchlist=next
                                prefs.edit().putStringSet("saved",next).apply()
                            }) { Text(if(selected!!.title in watchlist) "Remove from watchlist" else "Add to watchlist") }
                        }
                    }
                }
            }
        }
    }
}
