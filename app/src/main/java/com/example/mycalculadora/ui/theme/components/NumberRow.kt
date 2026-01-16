package com.example.mycalculadora.ui.theme.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun NumberRow(
    n1: String,
    n2: String,
    n3: String,
    onClick: (String) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CalcButton(n1, Modifier.weight(1f)) { onClick(n1) }
        CalcButton(n2, Modifier.weight(1f)) { onClick(n2) }
        CalcButton(n3, Modifier.weight(1f)) { onClick(n3) }
    }
}
