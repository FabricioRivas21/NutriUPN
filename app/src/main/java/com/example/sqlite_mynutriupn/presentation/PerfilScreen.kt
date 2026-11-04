package com.example.sqlite_mynutriupn.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sqlite_mynutriupn.ViewModel.AguaViewModel
import com.example.sqlite_mynutriupn.ViewModel.PerfillViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(viewModel: PerfillViewModel) {
    // Observamos el perfil del usuario en tiempo real desde la base de datos (Flow)
    val perfil by viewModel.perfilUsuario.collectAsState(initial = null)

    // Estado para controlar si se muestra o no la ventana flotante (Diálogo) para registrar datos
    var mostrarDialogo by remember { mutableStateOf(false) }

    val aguaViewModel: AguaViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    val totalAgua by aguaViewModel.totalAguaConsumida.collectAsState()
    val metaAgua = perfil?.metaAguaMl ?: 2500.0 // Meta por defecto si aún no configura perfil

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("NutriUPN - Perfil Nutricional", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF3F51B5),
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { mostrarDialogo = true },
                containerColor = Color(0xFFC2B72F),
                contentColor = Color.Black
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Perfil")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFF121212)),
            contentAlignment = Alignment.Center
        ) {
            if (perfil == null) {
                // Estado Vacío
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Aún no tienes perfiles registrados",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Presiona el botón + para configurar tus datos y calcular tu meta de agua",
                        color = Color.Gray,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // Estado con Datos
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "Tus Datos Registrados",
                                color = Color(0xFFFFC107),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Peso: ${perfil?.peso} kg", color = Color.White, fontSize = 16.sp)
                            Text("Altura: ${perfil?.altura} cm", color = Color.White, fontSize = 16.sp)
                            Text("Edad: ${perfil?.edad} años", color = Color.White, fontSize = 16.sp)
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "Meta Diaria Calculada",
                                color = Color(0xFF4CAF50),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "${String.format("%.0f", perfil?.metaAguaMl)} ml de agua",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Recomendación basada en tu peso corporal.",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "Registro de Agua Hoy",
                                color = Color(0xFF03A9F4),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Consumido: ${String.format("%.0f", totalAgua)} / ${String.format("%.0f", metaAgua)} ml",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // Botones de acceso rápido para sumar agua
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = { aguaViewModel.agregarAgua(250.0) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF03A9F4))
                                ) {
                                    Text("+250 ml", color = Color.White)
                                }
                                Button(
                                    onClick = { aguaViewModel.agregarAgua(500.0) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1))
                                ) {
                                    Text("+500 ml", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // Muestra el Diálogo Formulario cuando se presiona el botón "+"
            if (mostrarDialogo) {
                FormularioPerfilDialog(
                    onDismiss = { mostrarDialogo = false },
                    onGuardar = { peso, altura, edad ->
                        viewModel.guardarOactualizarPerfil(peso, altura, edad)
                        mostrarDialogo = false
                    }
                )
            }
        }
    }
}

@Composable
fun FormularioPerfilDialog(
    onDismiss: () -> Unit,
    onGuardar: (Double, Double, Int) -> Unit
) {
    var pesoStr by remember { mutableStateOf("") }
    var alturaStr by remember { mutableStateOf("") }
    var edadStr by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Configurar Perfil Nutricional") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = pesoStr,
                    onValueChange = { pesoStr = it },
                    label = { Text("Peso (kg)") }
                )
                OutlinedTextField(
                    value = alturaStr,
                    onValueChange = { alturaStr = it },
                    label = { Text("Altura (cm)") }
                )
                OutlinedTextField(
                    value = edadStr,
                    onValueChange = { edadStr = it },
                    label = { Text("Edad") }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val peso = pesoStr.toDoubleOrNull() ?: 0.0
                    val altura = alturaStr.toDoubleOrNull() ?: 0.0
                    val edad = edadStr.toIntOrNull() ?: 0
                    if (peso > 0 && altura > 0 && edad > 0) {
                        onGuardar(peso, altura, edad)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFC2B72F),
                    contentColor = Color.Black
                )
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Color.Gray)
            }
        }
    )
}