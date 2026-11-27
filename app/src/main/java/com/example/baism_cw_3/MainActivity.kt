package com.example.baism_cw_3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.baism_cw_3.ui.theme.BAISMCW3Theme
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

data class CharacterResponse(
    val results: List<CharacterDto>
)

data class CharacterDto(
    val id: Int,
    val name: String,
    val status: String,
    val species: String
)

interface RickAndMortyApi {
    @GET("api/character")
    suspend fun getAllCharacters(): CharacterResponse

    @GET("api/character/{id}")
    suspend fun getCharacterById(@Path("id") id: Int): CharacterDto
}

object ApiClient {
    val api: RickAndMortyApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://rickandmortyapi.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RickAndMortyApi::class.java)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BAISMCW3Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    RickAndMortyScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun RickAndMortyScreen(modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    var characterIdInput by remember { mutableStateOf("1") }
    var characters by remember { mutableStateOf<List<CharacterDto>>(emptyList()) }
    var selectedCharacter by remember { mutableStateOf<CharacterDto?>(null) }
    var statusMessage by remember { mutableStateOf("Wybierz akcję, aby pobrać dane.") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    scope.launch {
                        statusMessage = "Pobieranie listy postaci..."
                        try {
                            selectedCharacter = null
                            characters = ApiClient.api.getAllCharacters().results
                            statusMessage = "Pobrano postaci: ${characters.size}"
                        } catch (e: Exception) {
                            statusMessage = "Błąd: ${e.message}"
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Wszystkie postaci")
            }

            Button(
                onClick = {
                    val id = characterIdInput.toIntOrNull()
                    if (id == null || id <= 0) {
                        statusMessage = "Podaj poprawne ID (np. 1)"
                        return@Button
                    }
                    scope.launch {
                        statusMessage = "Pobieranie postaci ID $id..."
                        try {
                            characters = emptyList()
                            selectedCharacter = ApiClient.api.getCharacterById(id)
                            statusMessage = "Pobrano postać o ID $id"
                        } catch (e: Exception) {
                            statusMessage = "Błąd: ${e.message}"
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Pobierz po ID")
            }
        }

        OutlinedTextField(
            value = characterIdInput,
            onValueChange = { characterIdInput = it },
            label = { Text("ID postaci") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text(text = statusMessage)

        selectedCharacter?.let { char ->
            Text(
                text = "ID: ${char.id}\nImię: ${char.name}\nStatus: ${char.status}\nGatunek: ${char.species}"
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(characters) { char ->
                Text(text = "#${char.id} - ${char.name} (${char.species}, ${char.status})")
            }
        }
    }
}