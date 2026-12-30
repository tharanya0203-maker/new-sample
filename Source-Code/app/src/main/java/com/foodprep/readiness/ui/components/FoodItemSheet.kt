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
import androidx.compose.material3.Switch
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
import com.foodprep.readiness.domain.model.FoodCategory
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.StorageLocation
import com.foodprep.readiness.ui.util.Formatters
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodItemSheet(
    existing: FoodItem?,
    onDismiss: () -> Unit,
    onSave: (FoodItem) -> Unit,
    onDelete: ((Long) -> Unit)? = null
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var category by remember(existing) { mutableStateOf(existing?.category ?: FoodCategory.CANNED) }
    var quantityText by remember(existing) { mutableStateOf((existing?.quantity ?: 2).toString()) }
    var unitLabel by remember(existing) { mutableStateOf(existing?.unitLabel ?: "can") }
    var minStockText by remember(existing) { mutableStateOf((existing?.minStock ?: 2).toString()) }
    var caloriesText by remember(existing) { mutableStateOf((existing?.caloriesPerUnit ?: 400).toString()) }
    var servingsText by remember(existing) { mutableStateOf((existing?.servingsPerUnit ?: 2).toString()) }
    var expirationDate by remember(existing) {
        mutableStateOf(existing?.expirationDate ?: LocalDate.now().plusYears(1))
    }
    var location by remember(existing) {
        mutableStateOf(existing?.storageLocation ?: StorageLocation.MAIN_PANTRY)
    }
    var noCookReady by remember(existing) { mutableStateOf(existing?.noCookReady ?: false) }
    var notes by remember(existing) { mutableStateOf(existing?.notes.orEmpty()) }
    var nameError by remember { mutableStateOf(false) }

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
                    text = if (existing == null) "Add Emergency Food" else "Edit Food Item",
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
                value = name,
                onValueChange = {
                    name = it
                    if (nameError && it.isNotBlank()) nameError = false
                },
                label = { Text("Item Name") },
                placeholder = { Text("e.g., Canned Chickpeas") },
                isError = nameError,
                supportingText = if (nameError) {
                    { Text("Please enter a name") }
                } else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Category", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FoodCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.label) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { quantityText = it.filter(Char::isDigit) },
                    label = { Text("Qty") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = unitLabel,
                    onValueChange = { unitLabel = it },
                    label = { Text("Unit") },
                    placeholder = { Text("can, bag, jar") },
                    singleLine = true,
                    modifier = Modifier.weight(1.4f)
                )
                OutlinedTextField(
                    value = minStockText,
                    onValueChange = { minStockText = it.filter(Char::isDigit) },
                    label = { Text("Min") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.9f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = caloriesText,
                    onValueChange = { caloriesText = it.filter(Char::isDigit) },
                    label = { Text("kcal / unit") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1.3f)
                )
                OutlinedTextField(
                    value = servingsText,
                    onValueChange = { servingsText = it.filter(Char::isDigit) },
                    label = { Text("Servings / unit") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Expiration Date", style = MaterialTheme.typography.labelLarge)
            OutlinedButton(
                onClick = {
                    DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            expirationDate = LocalDate.of(year, month + 1, dayOfMonth)
                        },
                        expirationDate.year,
                        expirationDate.monthValue - 1,
                        expirationDate.dayOfMonth
                    ).show()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                Spacer(modifier = Modifier.padding(4.dp))
                Text(Formatters.formatDate(expirationDate))
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val today = LocalDate.now()
                listOf(
                    "+3 mo" to today.plusMonths(3),
                    "+6 mo" to today.plusMonths(6),
                    "+1 yr" to today.plusYears(1),
                    "+2 yr" to today.plusYears(2),
                    "+5 yr" to today.plusYears(5),
                    "+10 yr" to today.plusYears(10)
                ).forEach { (label, preset) ->
                    FilterChip(
                        selected = expirationDate == preset,
                        onClick = { expirationDate = preset },
                        label = { Text(label) }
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("No-Cook Ready", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Safe to eat without power, stove, or boiling water",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = noCookReady,
                    onCheckedChange = { noCookReady = it }
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                placeholder = { Text("Packaging, allergen info, rotation tips") },
                maxLines = 3,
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
                        if (name.isBlank()) {
                            nameError = true
                            return@Button
                        }
                        val qty = quantityText.toIntOrNull()?.coerceAtLeast(0) ?: 1
                        val minStock = minStockText.toIntOrNull()?.coerceAtLeast(0) ?: 1
                        val kcal = caloriesText.toIntOrNull()?.coerceAtLeast(0) ?: 0
                        val servings = servingsText.toIntOrNull()?.coerceAtLeast(1) ?: 1
                        onSave(
                            FoodItem(
                                id = existing?.id ?: 0L,
                                name = name.trim(),
                                category = category,
                                quantity = qty,
                                unitLabel = unitLabel.trim().ifEmpty { "unit" },
                                minStock = minStock,
                                caloriesPerUnit = kcal,
                                servingsPerUnit = servings,
                                proteinGramsPerUnit = existing?.proteinGramsPerUnit ?: 0,
                                carbsGramsPerUnit = existing?.carbsGramsPerUnit ?: 0,
                                fatGramsPerUnit = existing?.fatGramsPerUnit ?: 0,
                                expirationDate = expirationDate,
                                storageLocation = location,
                                noCookReady = noCookReady,
                                isFavorite = existing?.isFavorite ?: false,
                                notes = notes.trim()
                            )
                        )
                    },
                    modifier = Modifier.weight(1.4f)
                ) {
                    Text(if (existing == null) "Save Item" else "Update Item")
                }
            }
        }
    }
}
