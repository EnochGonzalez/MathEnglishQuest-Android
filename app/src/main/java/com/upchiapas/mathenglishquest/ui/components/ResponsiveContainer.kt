package com.upchiapas.mathenglishquest.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.upchiapas.mathenglishquest.ui.theme.WindowWidthClass

/**
 * Contenedor elástico que centra y limita el ancho máximo del contenido en pantallas medianas,
 * tablets y modo horizontal, mientras ocupa todo el ancho en teléfonos compactos.
 */
@Composable
fun ResponsiveContainer(
    modifier: Modifier = Modifier,
    maxWidth: Dp = 760.dp,
    fillHeight: Boolean = true,
    content: @Composable BoxScope.(WindowWidthClass) -> Unit
) {
    BoxWithConstraints(
        modifier = if (fillHeight) modifier.fillMaxSize() else modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        val widthClass = WindowWidthClass.fromWidthDp(this.maxWidth.value.toInt())
        val innerModifier = if (fillHeight) {
            Modifier.widthIn(max = maxWidth).fillMaxSize()
        } else {
            Modifier.widthIn(max = maxWidth).fillMaxWidth()
        }
        Box(modifier = innerModifier) {
            content(widthClass)
        }
    }
}
