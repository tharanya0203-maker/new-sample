package com.foodprep.readiness.ui.components

import android.app.DatePickerDialog
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.foodprep.readiness.domain.model.PotabilityStatus
import com.foodprep.readiness.domain.model.StorageLocation
import com.foodprep.readiness.domain.model.WaterContainerType
import com.foodprep.readiness.domain.model.WaterReserve
import com.foodprep.readiness.ui.util.Formatters
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaterReserveSheet(
    existing: WaterReserve?,
    onDismiss: () -> Unit,
    onSave: (WaterReserve) -> Unit,
    onDelete: ((Long) -> Unit)? = null
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var label by remember(existing) { mutableStateOf(existing?.label.orEmpty()) }
    var containerType by remember(existing) {
        mutableStateOf(existing?.containerType ?: WaterContainerType.JUG_5_GAL)
    }
    var litersText by remember(existing) {
        mutableStateOf(existing?.liters?.toString() ?: "20.0")
    }
    var potability by remember(existing) {
        mutableStateOf(existing?.potability ?: PotabilityStatus.POTABLE)
    }
    var location by remember(existing) {
        mutableStateOf(existing?.storageLocation ?: StorageLocation.BASEMENT)
    }
    var lastTreatedDate by remember(existing) {
        mutableStateOf(existing?.lastTreatedDate ?: LocalDate.now())
    }
    var cycleDaysText by remember(existing) {
        mutableStateOf((existing?.treatmentCycleDays ?: 180).toString())
    }
    var notes by remember(existing) { mutableStateOf(existing?.notes.orEmpty()) }
    var labelError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existing == null) "Add Water Reserve" else "Edit Water Reserve",
                    style = MaterialTheme.typography.headlineMedium
                )
                if (existing != null && onDelete != null) {
                    TextButton(onClick = { onDelete(existing.id) }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.padding(2.dp))
                        Text("Remove", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            OutlinedTextField(
                value = label,
                onValueChange = {
                    label = it
                    if (labelError && it.isNotBlank()) labelError = false
                },
                label = { Text("Container Label") },
                placeholder = { Text("e.g., Garage Drum #1") },
                isError = labelError,
                supportingText = if (labelError) {
                    { Text("Please enter a label") }
                } else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Container Type", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WaterContainerType.entries.forEach { type ->
                    FilterChip(
                        selected = containerType == type,
                        onClick = { containerType = type },
                        label = { Text(type.label) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = litersText,
                    onValueChange = { input ->
                        litersText = input.filter { it.isDigit() || it == '.' }
                    },
                    label = { Text("Volume (Liters)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = cycleDaysText,
                    onValueChange = { cycleDaysText = it.filter(Char::isDigit) },
                    label = { Text("Retreat Cycle (days)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(6.0, 12.0, 20.0, 40.0, 100.0, 208.0).forEach { vol ->
                    FilterChip(
                        selected = litersText.toDoubleOrNull() == vol,
                        onClick = { litersText = vol.toString() },
                        label = { Text("${vol.toInt()} L") }
                    )
                }
            }

            Text("Potability Status", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PotabilityStatus.entries.forEach { status ->
                    FilterChip(
                        selected = potability == status,
                        onClick = { potability = status },
                        label = { Text(status.label) }
                    )
                }
            }

            Text("Storage Location", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StorageLocation.entries.forEach { loc ->
                    FilterChip(
                        selected = location == loc,
                        onClick = { location = loc },
                        label = { Text(loc.label) }
                    )
                }
            }

            Text("Last Treated / Filled", style = MaterialTheme.typography.labelLarge)
            OutlinedButton(
                onClick = {
                    DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            lastTreatedDate = LocalDate.of(year, month + 1, dayOfMonth)
                        },
                        lastTreatedDate.year,
                        lastTreatedDate.monthValue - 1,
                        lastTreatedDate.dayOfMonth
                    ).show()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                Spacer(modifier = Modifier.padding(4.dp))
                Text(Formatters.formatDate(lastTreatedDate))
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        if (label.isBlank()) {
                            labelError = true
                            return@Button
                        }
                        val liters = litersText.toDoubleOrNull()?.coerceAtLeast(0.5) ?: 10.0
                        val cycleDays = cycleDaysText.toIntOrNull()?.coerceIn(7, 1825) ?: 180
                        onSave(
                            WaterReserve(
                                id = existing?.id ?: 0L,
                                label = label.trim(),
                                containerType = containerType,
                                liters = liters,
                                potability = potability,
                                storageLocation = location,
                                lastTreatedDate = lastTreatedDate,
                                treatmentCycleDays = cycleDays,
                                notes = notes.trim()
                            )
                        )
                    },
                    modifier = Modifier.weight(1.4f)
                ) {
                    Text(if (existing == null) "Save Water" else "Update Water")
                }
            }
        }
    }
}
