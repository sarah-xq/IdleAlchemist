package com.example.idlealchemist.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp

/** One label and value line of the mock checkout sheet. */
@Composable
internal fun GooglePayDetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = SheetGray, fontSize = 13.sp)
        Text(value, color = SheetInk, fontSize = 13.sp)
    }
}
