package com.example.sqlite_mynutriupn.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sqlite_mynutriupn.ViewModel.PerfillViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(viewModel: PerfillViewModel) {
    val perfil by viewModel.perfilUsuario.collectAsState(initial = null)
    var mostrarDialogo by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            // Barra de navegación inferior estandarizada con tu equipo
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = false,
                    onClick = { /* Navegar a Inicio */ },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                    label = { Text("Inicio", fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { /* Navegar a Comidas */ },
                    icon = { Icon(Icons.Default.LocalDining, contentDescription = "Comidas") },
                    label = { Text("Comidas", fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { /* Navegar a Guías */ },
                    icon = { Icon(Icons.Default.Book, contentDescription = "Guías") },
                    label = { Text("Guías", fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = true,
                    onClick = { /* Ya estamos en Perfil */ },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                    label = { Text("Perfil", fontSize = 11.sp) }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF7F9FC))
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Superior de la sección Perfil
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "NUTRIUPN", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Text(text = "Mi Perfil UPN", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }

                // Botón de eliminar perfil si ya existe
                if (perfil != null) {
                    IconButton(onClick = { viewModel.borrarPerfil() }) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar Perfil", tint = Color.Red)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (perfil == null) {
                // --- ESTADO DE ONBOARDING ---
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(Color(0xFFE0F7FA), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF0288D1), modifier = Modifier.size(40.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "¡Configura tu Perfil!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Para dar inicio a tu experiencia en NutriUPN, necesitamos conocer algunos datos corporales clave para calcular tus metas de salud y agua.",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { mostrarDialogo = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107))
                        ) {
                            Text("Comenzar Onboarding", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                // --- ESTADO DE PERFIL REGISTRADO (Dashboard de Usuario) ---
                // Avatar e Identidad
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .background(Color(0xFFFFC107), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = perfil?.nombre?.take(1)?.uppercase() ?: "U",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = perfil?.nombre ?: "Estudiante UPN",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "Campus Lima Norte • Nutrición Activa",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Tarjeta de Datos Personales con opción de Edición
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Datos Antropométricos",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.Black
                            )
                            IconButton(onClick = { mostrarDialogo = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Color(0xFF0288D1))
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        ItemPerfilInfo(label = "Peso actual", valor = "${perfil?.peso} kg")
                        ItemPerfilInfo(label = "Altura", valor = "${perfil?.altura} cm")
                        ItemPerfilInfo(label = "Edad", valor = "${perfil?.edad} años")
                        ItemPerfilInfo(label = "Meta de Agua Calculada", valor = "${String.format("%.0f", perfil?.metaAguaMl)} ml")
                    }
                }
            }
        }

        // Diálogo para Registrar / Editar Perfil
        if (mostrarDialogo) {
            FormularioPerfilDialog(
                perfilActual = perfil,
                onDismiss = { mostrarDialogo = false },
                onGuardar = { nombre, peso, altura, edad ->
                    viewModel.guardarOactualizarPerfil(nombre, peso, altura, edad)
                    mostrarDialogo = false
                }
            )
        }
    }
}

@Composable
fun ItemPerfilInfo(label: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 14.sp, color = Color.Gray)
        Text(text = valor, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
    }
}

@Composable
fun FormularioPerfilDialog(
    perfilActual: com.example.sqlite_mynutriupn.data.local.Entity.Perfil_Entity?,
    onDismiss: () -> Unit,
    onGuardar: (String, Double, Double, Int) -> Unit
) {
    var nombreStr by remember { mutableStateOf(perfilActual?.nombre ?: "") }
    var pesoStr by remember { mutableStateOf(perfilActual?.peso?.toString() ?: "") }
    var alturaStr by remember { mutableStateOf(perfilActual?.altura?.toString() ?: "") }
    var edadStr by remember { mutableStateOf(perfilActual?.edad?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (perfilActual == null) "Crear Perfil / Onboarding" else "Editar Perfil") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombreStr,
                    onValueChange = { nombreStr = it },
                    label = { Text("Nombre completo") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pesoStr,
                    onValueChange = { pesoStr = it },
                    label = { Text("Peso (kg)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = alturaStr,
                    onValueChange = { alturaStr = it },
                    label = { Text("Altura (cm)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = edadStr,
                    onValueChange = { edadStr = it },
                    label = { Text("Edad") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val peso = pesoStr.toDoubleOrNull() ?: 0.0
                    val altura = alturaStr.toDoubleOrNull() ?: 0.0
                    val edad = edadStr.toIntOrNull() ?: 0
                    if (nombreStr.isNotBlank() && peso > 0 && altura > 0 && edad > 0) {
                        onGuardar(nombreStr.trim(), peso, altura, edad)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107))
            ) {
                Text("Guardar", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Color.Gray)
            }
        }
    )
}