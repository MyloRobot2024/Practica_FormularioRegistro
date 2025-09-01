package com.example.formulario_registro

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Leer preferencia de tema
            val prefs = getSharedPreferences("usuario", Context.MODE_PRIVATE)
            val temaGuardado = prefs.getString("tema", "light") ?: "light"
            var isDarkTheme by remember { mutableStateOf(temaGuardado == "dark") }

            MaterialTheme(
                colorScheme = if (isDarkTheme) darkColorScheme() else lightColorScheme()
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RegistroAppConMenu(
                        darkTheme = isDarkTheme,
                        onThemeChange = { isDark ->
                            isDarkTheme = isDark
                            prefs.edit().putString("tema", if (isDark) "dark" else "light").apply()
                        }
                    )
                }
            }
        }
    }
}

/** Pantallas disponibles en el menú */
enum class Screen { Registrar, Usuario, AcercaDe }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroAppConMenu(
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    var currentScreen by remember { mutableStateOf(Screen.Registrar) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text("Menú", modifier = Modifier.padding(16.dp))
                NavigationDrawerItem(
                    label = { Text("Registrar") },
                    selected = currentScreen == Screen.Registrar,
                    onClick = {
                        currentScreen = Screen.Registrar
                        scope.launch { drawerState.close() }
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Usuario") },
                    selected = currentScreen == Screen.Usuario,
                    onClick = {
                        currentScreen = Screen.Usuario
                        scope.launch { drawerState.close() }
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Borrar datos") },
                    selected = false,
                    onClick = {
                        val prefs = context.getSharedPreferences("usuario", Context.MODE_PRIVATE)
                        prefs.edit().clear().apply()
                        Toast.makeText(context, "Datos borrados", Toast.LENGTH_SHORT).show()
                        scope.launch { drawerState.close() }
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Acerca de") },
                    selected = currentScreen == Screen.AcercaDe,
                    onClick = {
                        currentScreen = Screen.AcercaDe
                        scope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Registro de Usuario") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Filled.Menu, contentDescription = "Menú")
                        }
                    },
                    actions = {
                        // Switch para cambiar tema
                        val prefs = context.getSharedPreferences("usuario", Context.MODE_PRIVATE)
                        var darkTheme by remember {
                            mutableStateOf(prefs.getString("tema", "light") == "dark")
                        }
                        Switch(
                            checked = darkTheme,
                            onCheckedChange = { onThemeChange(it) }
                        )
                    }
                )
            }
        ) { padding ->
            Box(Modifier.padding(padding)) {
                when (currentScreen) {
                    Screen.Registrar -> RegistroUsuarioForm(
                        onSaved = { currentScreen = Screen.Usuario }
                    )
                    Screen.Usuario -> MostrarUsuarioGuardado()
                    Screen.AcercaDe -> AcercaDeScreen()
                }
            }
        }
    }
}

@Composable
fun RegistroUsuarioForm(onSaved: () -> Unit) {
    val context = LocalContext.current
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = nombre, onValueChange = { nombre = it },
            label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = correo, onValueChange = { correo = it },
            label = { Text("Correo") }, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = telefono, onValueChange = { telefono = it },
            label = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            when {
                nombre.isBlank() || correo.isBlank() || telefono.isBlank() ->
                    Toast.makeText(context, "Completa todos los campos", Toast.LENGTH_SHORT).show()

                !android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches() ->
                    Toast.makeText(context, "Correo inválido", Toast.LENGTH_SHORT).show()

                !(telefono.all { it.isDigit() } && telefono.length in 8..9) ->
                    Toast.makeText(context, "Teléfono inválido (8–9 dígitos)", Toast.LENGTH_SHORT).show()

                else -> {
                    val prefs = context.getSharedPreferences("usuario", Context.MODE_PRIVATE)
                    val fechaRegistro = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())
                    prefs.edit().apply {
                        putString("nombre", nombre)
                        putString("correo", correo)
                        putString("telefono", telefono)
                        putString("fecha", fechaRegistro)
                        apply()
                    }
                    nombre = ""
                    correo = ""
                    telefono = ""
                    Toast.makeText(context, "Usuario guardado", Toast.LENGTH_SHORT).show()
                    onSaved()
                }
            }
        }) {
            Text("Registrar")
        }
    }
}

@Composable
fun MostrarUsuarioGuardado() {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("usuario", Context.MODE_PRIVATE)
    val nombre = prefs.getString("nombre", "")
    val correo = prefs.getString("correo", "")
    val telefono = prefs.getString("telefono", "")
    val fecha = prefs.getString("fecha", "")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Nombre: $nombre")
        Text("Correo: $correo")
        Text("Teléfono: $telefono")
        Text("Registrado el: $fecha")
    }
}

@Composable
fun AcercaDeScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Registro Usuario App", style = MaterialTheme.typography.headlineMedium)
        Text("Autor: Emilio")
        Text("Versión: 1.0")
    }
}
