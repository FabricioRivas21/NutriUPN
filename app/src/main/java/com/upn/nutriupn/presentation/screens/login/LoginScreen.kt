package com.upn.nutriupn.presentation.screens.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upn.nutriupn.R
import com.upn.nutriupn.presentation.common.CampoNutri
import com.upn.nutriupn.presentation.common.IconoCaja
import com.upn.nutriupn.presentation.common.NutriCard
import com.upn.nutriupn.presentation.common.Pildora
import com.upn.nutriupn.presentation.common.PuntoColor
import com.upn.nutriupn.presentation.event.LoginEvent
import com.upn.nutriupn.ui.theme.Espacio
import com.upn.nutriupn.ui.theme.UpnBlack
import com.upn.nutriupn.ui.theme.UpnDark
import com.upn.nutriupn.ui.theme.UpnGold
import com.upn.nutriupn.ui.theme.UpnGoldDark
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(viewModel: LoginViewModel, onSesionIniciada: () -> Unit) {
    val estados by viewModel.estados.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val avisar: (String) -> Unit = { texto -> scope.launch { snackbar.showSnackbar(texto) } }

    LaunchedEffect(estados.sesionIniciada) {
        if (estados.sesionIniciada) {
            viewModel.onEvento(LoginEvent.OnSesionConsumida)
            onSesionIniciada()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        contentWindowInsets = WindowInsets(0)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Espacio.margen)
                .padding(top = Espacio.md, bottom = Espacio.xl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            InsigniaOds()
            Image(
                painter = painterResource(R.drawable.ic_logo_nutriupn),
                contentDescription = "Logo NutriUPN",
                modifier = Modifier.padding(top = Espacio.md, bottom = Espacio.xs).width(192.dp).height(56.dp)
            )
            Text(
                "Tu bienestar universitario",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                "empieza hoy",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = UpnDark,
                modifier = Modifier.drawBehind {
                    val alto = 8.dp.toPx()
                    drawRoundRect(
                        color = UpnGold.copy(alpha = 0.5f),
                        topLeft = Offset(0f, size.height - alto - 4.dp.toPx()),
                        size = Size(size.width, alto),
                        cornerRadius = CornerRadius(2.dp.toPx())
                    )
                }
            )
            Text(
                "Alimentación consciente, hidratación y energía para tu vida académica.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = Espacio.xs).widthIn(max = 320.dp)
            )
            Spacer(Modifier.height(Espacio.md))
            SelectorPestanas(estados.esRegistro) { viewModel.onEvento(LoginEvent.OnCambiarPestana(it)) }
            Spacer(Modifier.height(Espacio.md))
            if (estados.esRegistro) {
                FormularioRegistro(estados, viewModel::onEvento)
            } else {
                FormularioLogin(estados, viewModel::onEvento, avisar)
            }
            PieOds()
        }
    }
}

@Composable
private fun InsigniaOds() {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(UpnDark)
            .border(1.dp, UpnGold.copy(alpha = 0.3f), CircleShape)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Espacio.xs)
    ) {
        Icon(Icons.Filled.Eco, null, tint = UpnGold, modifier = Modifier.size(18.dp))
        Text("Salud y Bienestar · ODS 3", color = Color(0xFFE5E7EB), style = MaterialTheme.typography.labelMedium)
        PuntoColor(UpnGold, 6.dp)
        Text("UPN", color = UpnGold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SelectorPestanas(esRegistro: Boolean, onCambio: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
            .padding(4.dp)
    ) {
        Pestana("Iniciar sesión", Icons.AutoMirrored.Filled.Login, !esRegistro, Modifier.weight(1f)) { onCambio(false) }
        Pestana("Registrarme", Icons.Filled.PersonAdd, esRegistro, Modifier.weight(1f)) { onCambio(true) }
    }
}

@Composable
private fun Pestana(texto: String, icono: ImageVector, activa: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(if (activa) MaterialTheme.colorScheme.surfaceContainerLowest else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icono, null,
            tint = if (activa) UpnGoldDark else MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            texto,
            style = MaterialTheme.typography.labelLarge,
            color = if (activa) UpnDark else MaterialTheme.colorScheme.secondary,
            fontWeight = if (activa) FontWeight.Bold else FontWeight.SemiBold
        )
    }
}

@Composable
private fun EtiquetaCampo(texto: String) {
    Text(
        texto,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun FormularioLogin(estados: LoginState, onEvento: (LoginEvent) -> Unit, avisar: (String) -> Unit) {
    NutriCard(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge) {
        Column(Modifier.padding(Espacio.lg), verticalArrangement = Arrangement.spacedBy(Espacio.md)) {
            if (estados.errorCredenciales) {
                BannerError { onEvento(LoginEvent.OnCerrarError) }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { EtiquetaCampo("Correo institucional o personal") }
                    Pildora(
                        "@upn.pe", UpnGold.copy(alpha = 0.25f), UpnDark,
                        forma = MaterialTheme.shapes.extraSmall
                    )
                }
                CampoNutri(
                    valor = estados.correo,
                    onCambio = { onEvento(LoginEvent.OnCorreoChange(it)) },
                    placeholder = "ejemplo@upn.pe",
                    iconoInicio = Icons.Outlined.Mail,
                    teclado = KeyboardType.Email
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { EtiquetaCampo("Contraseña") }
                    Text(
                        "¿Olvidaste tu contraseña?",
                        style = MaterialTheme.typography.labelSmall,
                        color = UpnDark,
                        modifier = Modifier.clickable { avisar("La recuperación estará disponible con el backend") }
                    )
                }
                CampoNutri(
                    valor = estados.password,
                    onCambio = { onEvento(LoginEvent.OnPasswordChange(it)) },
                    placeholder = "Ingresa tu contraseña",
                    iconoInicio = Icons.Outlined.Lock,
                    teclado = KeyboardType.Password,
                    transformacion = if (estados.passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    iconoFin = { BotonOjo(estados.passwordVisible) { onEvento(LoginEvent.OnAlternarPassword) } }
                )
            }
            Button(
                onClick = { onEvento(LoginEvent.OnIniciarSesion) },
                enabled = !estados.cargando,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = UpnBlack, contentColor = Color.White)
            ) {
                Text("Iniciar sesión", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.width(Espacio.sm))
                Box(
                    Modifier.size(24.dp).background(UpnGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = UpnBlack, modifier = Modifier.size(16.dp))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.surfaceContainerHigh)
                Text(
                    "o continúa con",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.surfaceContainerHigh)
            }
            OutlinedButton(
                onClick = { avisar("El acceso institucional estará disponible con el backend") },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = CircleShape,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceContainerHigh),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Icon(Icons.Filled.Badge, null, tint = UpnGoldDark, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text("Acceso institucional UPN Móvil", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun BannerError(onCerrar: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.errorContainer)
            .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.2f), MaterialTheme.shapes.small)
            .padding(Espacio.sm),
        horizontalArrangement = Arrangement.spacedBy(Espacio.sm)
    ) {
        Icon(Icons.Filled.Error, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "Credenciales no coincidentes",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Text(
                "Correo o contraseña incorrectos. Verifica tus credenciales institucionales de la UPN.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
        Icon(
            Icons.Filled.Close, "Cerrar",
            tint = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.size(20.dp).clip(CircleShape).clickable(onClick = onCerrar).padding(2.dp)
        )
    }
}

@Composable
private fun BotonOjo(visible: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
            if (visible) "Ocultar contraseña" else "Mostrar contraseña",
            tint = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
private fun FormularioRegistro(estados: LoginState, onEvento: (LoginEvent) -> Unit) {
    NutriCard(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge) {
        Column(Modifier.padding(Espacio.lg), verticalArrangement = Arrangement.spacedBy(Espacio.md)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconoCaja(Icons.Filled.PersonAdd, UpnGold, UpnBlack, 32.dp, 18.dp, CircleShape)
                Column {
                    Text(
                        "¿Primera vez en NutriUPN?",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "Crea tu perfil y recibe metas a tu medida",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                EtiquetaCampo("Nombre completo")
                CampoNutri(
                    valor = estados.nombreRegistro,
                    onCambio = { onEvento(LoginEvent.OnNombreRegistroChange(it)) },
                    placeholder = "Ej. Rodrigo Mendoza",
                    iconoInicio = Icons.Outlined.PersonOutline,
                    error = estados.errorNombre
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { EtiquetaCampo("Correo UPN") }
                    Pildora("Obligatorio", UpnGold.copy(alpha = 0.3f), UpnDark, forma = MaterialTheme.shapes.extraSmall)
                }
                CampoNutri(
                    valor = estados.correoRegistro,
                    onCambio = { onEvento(LoginEvent.OnCorreoRegistroChange(it)) },
                    placeholder = "N00123456@upn.pe",
                    iconoInicio = Icons.Filled.School,
                    teclado = KeyboardType.Email,
                    error = estados.errorCorreo
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                EtiquetaCampo("Crea una contraseña segura")
                CampoNutri(
                    valor = estados.passwordRegistro,
                    onCambio = { onEvento(LoginEvent.OnPasswordRegistroChange(it)) },
                    placeholder = "Mínimo 8 caracteres",
                    iconoInicio = Icons.Outlined.Lock,
                    teclado = KeyboardType.Password,
                    transformacion = if (estados.passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    iconoFin = { BotonOjo(estados.passwordVisible) { onEvento(LoginEvent.OnAlternarPassword) } },
                    error = estados.errorPassword
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(Espacio.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Espacio.sm)
            ) {
                Icon(Icons.Filled.WaterDrop, null, tint = UpnGoldDark, modifier = Modifier.size(22.dp))
                Text(
                    "Registra vasos de agua entre clases y planifica tu menú en cafeterías autorizadas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Button(
                onClick = { onEvento(LoginEvent.OnRegistrar) },
                enabled = !estados.cargando,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = UpnGold, contentColor = UpnBlack)
            ) {
                Text("Crear cuenta gratuita", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.width(Espacio.sm))
                Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun PieOds() {
    Column(
        Modifier.fillMaxWidth().padding(top = Espacio.xl),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.VerifiedUser, null, tint = UpnGoldDark, modifier = Modifier.size(18.dp))
            Text(
                "Alineado con ODS 3: Salud y Bienestar en campus universitarios",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                lineHeight = 15.sp
            )
        }
        Text(
            "NutriUPN protege tus datos y promueve hábitos saludables durante tus ciclos universitarios.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Espacio.xs).widthIn(max = 320.dp)
        )
    }
}
