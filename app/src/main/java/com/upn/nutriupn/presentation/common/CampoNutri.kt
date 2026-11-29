package com.upn.nutriupn.presentation.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import com.upn.nutriupn.ui.theme.UpnGold

/** Campo del diseno: fondo suave sin borde; al enfocarse se vuelve blanco con borde dorado. */
@Composable
fun CampoNutri(
    valor: String,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    iconoInicio: ImageVector? = null,
    iconoFin: (@Composable () -> Unit)? = null,
    sufijo: String? = null,
    teclado: KeyboardType = KeyboardType.Text,
    transformacion: VisualTransformation = VisualTransformation.None,
    error: String? = null,
    unaLinea: Boolean = true,
    estilo: TextStyle = MaterialTheme.typography.bodyMedium,
    minLineas: Int = 1
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        modifier = modifier.fillMaxWidth(),
        singleLine = unaLinea,
        minLines = minLineas,
        textStyle = estilo,
        placeholder = placeholder?.let { { Text(it, style = MaterialTheme.typography.bodyMedium) } },
        leadingIcon = iconoInicio?.let { { Icon(it, null, tint = MaterialTheme.colorScheme.secondary) } },
        trailingIcon = iconoFin,
        suffix = sufijo?.let { { Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) } },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        visualTransformation = transformacion,
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            errorContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedBorderColor = Color.Transparent,
            focusedBorderColor = UpnGold,
            cursorColor = MaterialTheme.colorScheme.onSurface
        )
    )
}
